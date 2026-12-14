package llp.spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import llp.spring.entity.Article;
import llp.spring.entity.Statistic;
import llp.spring.entity.vo.ArticleVO;
import llp.spring.mapper.ArticleMapper;
import llp.spring.mapper.CommentMapper;
import llp.spring.mapper.StatisticMapper;
import llp.spring.service.ArticleService;
import llp.spring.tools.ArticleCondition;
import llp.spring.tools.ArticleSearch;
import llp.spring.tools.PageParams;
import llp.spring.tools.Result;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 文章业务实现类。
 * 类上添加 @Transactional，表示该类中的方法支持数据库事务。
 * 实验十在类中加入缓存注解：按 id 查询文章走缓存，发布、修改时刷新缓存，删除时清除缓存。
 */
@Service
@Transactional
public class ArticleServiceImpl implements ArticleService {
    private static final Set<String> IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".bmp");

    @Autowired
    private ArticleMapper articleMapper;
    @Autowired private llp.spring.mapper.PublicationMapper publication;
    @Autowired private com.fasterxml.jackson.databind.ObjectMapper json;
    @Autowired private llp.spring.service.ReaderService reader;


    // 注入 CommentMapper，使得 ArticleServiceImpl 可以操作评论表
    @Autowired
    private CommentMapper commentMapper;
    @Autowired private llp.spring.service.ICommentService comments;

    // 注入 StatisticMapper，使得 ArticleServiceImpl 可以操作统计表
    @Autowired
    private StatisticMapper statisticMapper;

    /**
     * 注入自身的代理对象。
     * 本类中其他方法调用 selectById 时如果不经过代理，@Cacheable 不会生效（类内部调用不经过 Spring 的代理），
     * 因此这里用 @Lazy 注入自身代理来调用，避免方法内部自调用导致的缓存失效。
     */
    @Autowired
    @Lazy
    private ArticleService articleService;

    // 从配置文件读取图片上传目录，改目录只需改 application.yml，不用重新编译
    @Value("${uploadImagesDir:./uploads/images/}")
    private String uploadImagesDir;

    /**
     * 发布文章。方法整体作为一个事务进行处理：文章与统计记录要么全部写入成功，要么全部不执行。
     * 发布成功后把新文章写入缓存，key 为文章 id。
     */
    @Override
    @Transactional
    @CachePut(cacheNames = "article", key = "#article.id")
    public Article publish(Article article) {
        if (article == null || article.getTitle() == null || article.getTitle().isBlank()) {
            throw new IllegalArgumentException("文章标题不能为空");
        }
        Date now = new Date();
        article.setId(null);
        article.setRevision(1);
        prepare(article);
        article.setCreated(now);
        article.setModified(now);
        if (article.getAllowComment() == null) {
            article.setAllowComment(true);
        }
        // articleMapper 使用从父类 BaseMapper 继承过来的 insert 方法，写入后 article 对象带上了自增主键
        if (articleMapper.insert(article) != 1) {
            throw new IllegalStateException("文章写入数据库失败");
        }

        // 添加文章统计记录
        Statistic statistic = new Statistic();
        statistic.setArticleId(article.getId());
        statistic.setHits(0);
        statistic.setCommentsNum(0);
        statisticMapper.insert(statistic);
        afterSave(article,article.getState());

        return article;
    }

    /**
     * 更新文章：先按 id 查询原文章，再覆盖客户端提交的内容。
     * 修改成功后同样刷新缓存，避免缓存里还是旧内容。
     */
    @Override
    @CachePut(cacheNames = "article", key = "#article.getId()")
    public Article update(Article article) {
        if (article == null || article.getId() == null) {
            throw new IllegalArgumentException("更新文章时必须提供文章 id");
        }
        Article newArticle = publication.lock(article.getId());
        if (newArticle == null) {
            throw new IllegalArgumentException("要更新的文章不存在");
        }
        snapshot(newArticle, article.getRevision());
        String previous = newArticle.getState();
        if (article.getState()!=null) newArticle.setState(article.getState());
        if (article.getCategories()!=null) newArticle.setCategories(article.getCategories());
        newArticle.setDue(article.getDue());
        newArticle.setRevision(newArticle.getRevision()+1);
        if (!"published".equals(previous) && "published".equals(newArticle.getState())) newArticle.setCreated(new Date());
        newArticle.setModified(new Date());
        newArticle.setTags(article.getTags());
        newArticle.setContent(article.getContent());
        newArticle.setTitle(article.getTitle());
        // 标题图片也一并更新，编辑文章时不能把原来的标题图片丢失
        newArticle.setThumbnail(article.getThumbnail());
        // articleMapper 使用从父类 BaseMapper 继承过来的 updateById 方法，按主键更新记录
        prepare(newArticle);
        articleMapper.updateById(newArticle);
        afterSave(newArticle, "scheduled".equals(previous) && "published".equals(newArticle.getState()) ? "定时转发布" : newArticle.getState());
        return newArticle;
    }

    /**
     * 删除文章。删除成功后清除该文章对应的缓存。
     */
    @Override
    @CacheEvict(cacheNames = "article", key = "#id")
    public void deleteById(Integer id) {
        publication.removeComments(id);
        publication.removeStats(id);
        articleMapper.deleteById(id);
    }

    /**
     * 按 id 查询一篇文章，供编辑文章时回填数据。
     * 第一次查询把结果写入缓存，之后再查同一个 id 不再访问数据库；
     * id 不合法或查不到结果时不写缓存。
     */
    @Override
    @Cacheable(cacheNames = "article", key = "#id", condition = "#id != null && #id > 0", unless = "#result == null")
    public Article selectById(Integer id) {
        return articleMapper.selectById(id);
    }

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            throw new IllegalArgumentException("图片文件必须包含扩展名");
        }
        String type = originalName.substring(originalName.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        if (!IMAGE_EXTENSIONS.contains(type)) {
            throw new IllegalArgumentException("仅支持 jpg、jpeg、png、gif、bmp 图片");
        }

        // 上传目录来自配置文件，不存在时自动创建
        File folder = new File(uploadImagesDir);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException("无法创建图片保存目录");
        }
        String newName = UUID.randomUUID() + type;
        try {
            file.transferTo(new File(folder, newName).getAbsoluteFile());
        } catch (IOException e) {
            throw new IllegalStateException("图片保存失败", e);
        }
        return "/api/images/" + newName;
    }

    @Override
    public Result getArticleAndCommentByArticleId(Integer articleId) {
        Result result = new Result();
        // 通过注入的自身代理调用，缓存注解才会生效
        if (publication.visible(articleId)==0) return new Result(false,"文章暂不可见");
        result.getMap().put("article", articleService.selectById(articleId));
        result.getMap().put("comments", commentMapper.selectByArticleId(articleId));
        return result;
    }

    /**
     * 查询一篇文章及其第一页评论。浏览文章时，把该文章的点击量加 1。
     * 文章本体走缓存，评论与点击量每次都要查库、写库。
     */
    @Override
    public Result getArticleAndFirstPageCommentByArticleId(Integer articleId, PageParams pageParams) {
        Result result = new Result();
        if (publication.visible(articleId)==0) return new Result(false,"文章暂不可见");
        result.getMap().put("article", articleService.selectById(articleId));
        // 计算 MySQL 分页查询时的 offset 参数，offset 从 0 开始
        int offset = (int) ((pageParams.getPage() - 1) * pageParams.getRows());
        var roots=commentMapper.selectByArticleIdAndPage(articleId,offset,pageParams.getRows().intValue());
        comments.decorate(roots);
        result.getMap().put("comments",roots);
        result.getMap().put("reading",reader.visit(articleId));
        commentMapper.hit(articleId);
        return result;
    }

    /**
     * 多表分页查询文章列表：文章信息来自 t_article，浏览量来自 t_statistic。
     *
     * @param type 排序方式：id 表示按文章 id 排序（文章管理页使用），
     *             hits 表示按点击量排序（主页阅读排行榜使用）
     */
    @Override
    public Result getAPageOfArticleVO(PageParams pageParams, String type) {
        // 查询条件构造器：以 Java 代码的方式设置查询条件
        QueryWrapper<ArticleVO> wrapper = new QueryWrapper<>();
        if (java.util.Set.of("published","scheduled","draft","offline").contains(type)) wrapper.eq("t_article.state", type);
        if (!"hits".equals(type)) {
            // 按文章 id 降序排列，最新发布的文章显示在最前面
            wrapper.orderBy(true, false, "t_article.id");
        } else if ("hits".equals(type)) {
            // 按点击量降序排列，用于阅读排行榜
            wrapper.eq("t_article.state","published");
            wrapper.orderBy(true, false, "t_statistic.hits");
        }
        // apply 用于拼接自定义 SQL 片段，这里是两张表的连接条件
        wrapper.apply("t_article.id = t_statistic.article_id");

        // 创建分页对象，第一个参数是页号，第二个参数是每页记录数
        IPage<ArticleVO> aPage = articleMapper.getAPageOfArticleVO(
                new Page<>(pageParams.getPage(), pageParams.getRows()), wrapper);

        Result result = new Result();
        result.getMap().put("articleVOs", aPage.getRecords());
        // 把符合条件的记录总数回填到分页参数中，供客户端的分页组件使用
        pageParams.setTotal(aPage.getTotal());
        result.getMap().put("pageParams", pageParams);
        return result;
    }

    /**
     * 获取主页数据：一页文章（xml 中定义的 sql）与点击量前十的文章。
     */
    @Override
    public Result getIndexData() {
        Result result = new Result();
        // 调用 ArticleMapper.xml 中 id 为 getAPage 的 sql 语句
        List<Article> articles = articleMapper.getAPage(0, 5);
        result.getMap().put("articles", articles);
        return result;
    }

    /**
     * 获取主页数据（分页版）：分页查询一页文章，同时查询点击量前十的文章用于阅读排行榜。
     */
    @Override
    public Result getIndexData(PageParams pageParams) {
        Result result1 = getAPageOfArticle(pageParams);

        // 阅读排行榜固定取第一页、每页 10 条，按点击量排序
        PageParams pageParams1 = new PageParams();
        pageParams1.setPage(1L);
        pageParams1.setRows(10L);
        Result result2 = getAPageOfArticleVO(pageParams1, "hits");

        Result result = new Result();
        result.getMap().put("articles", result1.getMap().get("articles"));
        result.getMap().put("pageParams", result1.getMap().get("pageParams"));
        result.getMap().put("articleVOs", result2.getMap().get("articleVOs"));
        return result;
    }

    /**
     * 分页查询文章（主页使用）。返回的文章内容只保留指定长度，避免主页显示过长的正文。
     */
    @Override
    public Result getAPageOfArticle(PageParams pageParams) {
        QueryWrapper<Article> wrapper = new QueryWrapper<>();
        wrapper.eq("t_article.state","published");
        wrapper.orderBy(true, false, "t_article.id");

        Page<Article> page = new Page<>(pageParams.getPage(), pageParams.getRows());
        IPage<Article> aPage = articleMapper.getAPageOfArticle(page, wrapper);

        // 用 jsoup 把 html 标签去掉，得到纯文本摘要
        if (aPage.getRecords() != null && aPage.getRecords().size() > 0) {
            for (Article article : aPage.getRecords()) {
                Document doc = Jsoup.parse(article.getContent());
                String content = doc.text();
                if (content.length() > 90) {
                    content = content.substring(0, 90) + "...";
                }
                article.setContent(content);
            }
        }

        Result result = new Result();
        pageParams.setTotal(aPage.getTotal());
        result.getMap().put("articles", aPage.getRecords());
        result.getMap().put("pageParams", pageParams);
        return result;
    }

    /**
     * 按文章标题、发布时间查询文章，结果分页返回。
     */
    @Override
    public Result articleSearch(ArticleSearch articleSearch) {
        QueryWrapper<ArticleVO> wrapper = new QueryWrapper<>();
        wrapper.eq("t_article.state","published");

        ArticleCondition condition = articleSearch.getArticleCondition();
        if (condition != null) {
            // 按标题模糊查询
            if (condition.getTitle() != null && !condition.getTitle().isBlank()) {
                if(condition.isBody()) wrapper.and(w -> w.like("title",condition.getTitle()).or().like("content",condition.getTitle()));
                else wrapper.like("title", condition.getTitle());
            }
            if(condition.getCategories()!=null && !condition.getCategories().isBlank()) wrapper.eq("categories",condition.getCategories());
            if(condition.getTags()!=null) for(String tag:condition.getTags()) wrapper.apply("find_in_set({0},t_article.tags)",tag);
            wrapper.ge(condition.getMinHits()!=null,"s.hits",condition.getMinHits());
            wrapper.le(condition.getMaxHits()!=null,"s.hits",condition.getMaxHits());
            wrapper.ge(condition.getMinComments()!=null,"s.comments_num",condition.getMinComments());
            wrapper.le(condition.getMaxComments()!=null,"s.comments_num",condition.getMaxComments());
            if("hits".equals(condition.getOrder())) wrapper.orderByDesc("s.hits");
            if("comments".equals(condition.getOrder())) wrapper.orderByDesc("s.comments_num");
            // 大于等于开始日期
            if (condition.getStartDate() != null && !condition.getStartDate().isBlank()) {
                wrapper.ge("created", condition.getStartDate());
            }
            // 小于等于结束日期
            if (condition.getEndDate() != null && !condition.getEndDate().isBlank()) {
                wrapper.le("created", condition.getEndDate());
            }
        }

        wrapper.orderByDesc("t_article.id");
        PageParams pageParams = articleSearch.getPageParams();
        Page<ArticleVO> page = new Page<>(pageParams.getPage(), pageParams.getRows());
        IPage<ArticleVO> aPage = articleMapper.articleSearch(page, wrapper);

        Result result = new Result();
        pageParams.setTotal(aPage.getTotal());
        result.getMap().put("articleVOs", aPage.getRecords());
        result.getMap().put("pageParams", pageParams);
        return result;
    }

    private void prepare(Article article) {
        if(article.getState()==null)article.setState("published");
        if(!Set.of("draft","scheduled","offline","published").contains(article.getState()))throw new IllegalArgumentException("状态无效");
        if(article.getTitle()==null||article.getTitle().isBlank())throw new IllegalArgumentException("请填写标题");
        if(article.getTitle().length()>50)throw new IllegalArgumentException("标题不能超过 50 字");
        if(article.getContent()==null)article.setContent("");
        if(!"draft".equals(article.getState())&&article.getContent().isBlank())throw new IllegalArgumentException("发布时需要正文");
        if("scheduled".equals(article.getState())){
            if(article.getDue()==null||!article.getDue().after(new Date()))throw new IllegalArgumentException("请设置未来时间");
        }else article.setDue(null);
        if(article.getCategories()==null||publication.category(article.getCategories())==0)article.setCategories("默认分类");
        String tags=java.util.Arrays.stream(java.util.Objects.toString(article.getTags(),"").split("[,，]"))
                .map(String::trim).filter(t->!t.isEmpty()).distinct().collect(java.util.stream.Collectors.joining(","));
        if(tags.length()>200)throw new IllegalArgumentException("标签过长");
        article.setTags(tags);
    }

    private void afterSave(Article article,String action){
        int id=article.getId();
        publication.clearLinks(id);
        for(String tag:article.getTags().split(","))if(!tag.isBlank())publication.ensureTag(tag);
        publication.link(id,article.getTags());
        publication.log(id,article.getTitle(),action);
    }

    private void snapshot(Article old,Integer revision){
        if(revision!=null&&!revision.equals(old.getRevision())) throw new IllegalArgumentException("版本已变，请刷新后编辑");
        var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        try{
            publication.snapshot(old.getId(),old.getRevision(),auth==null?"系统":auth.getName(),json.writeValueAsString(old),"编辑前");
        }catch(com.fasterxml.jackson.core.JsonProcessingException e){throw new IllegalStateException("快照保存失败",e);}
    }

}
