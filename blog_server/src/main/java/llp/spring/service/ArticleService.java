package llp.spring.service;

import llp.spring.entity.Article;
import llp.spring.tools.ArticleSearch;
import llp.spring.tools.PageParams;
import llp.spring.tools.Result;
import org.springframework.web.multipart.MultipartFile;

public interface ArticleService {
    /**
     * 发布文章。返回入库后的文章对象（含自增主键），供缓存注解 @CachePut 取到 key。
     */
    Article publish(Article article);

    /**
     * 更新文章。返回更新后的文章对象。
     */
    Article update(Article article);

    /**
     * 删除文章。
     */
    void deleteById(Integer id);

    /**
     * 按 id 查询一篇文章，用于编辑文章时回填数据。
     */
    Article selectById(Integer id);

    String upload(MultipartFile file);

    /**
     * 查询一篇文章及其全部评论。
     */
    public Result getArticleAndCommentByArticleId(Integer articleId);

    /**
     * 查询一篇文章及其第一页评论。
     */
    public Result getArticleAndFirstPageCommentByArticleId(Integer articleId, PageParams pageParams);

    /**
     * 分页查询文章列表（文章表与统计表的多表查询）。
     *
     * @param type 排序方式：id 按文章 id 排序，hits 按点击量排序
     */
    public Result getAPageOfArticleVO(PageParams pageParams, String type);

    /**
     * 获取主页数据（xml 中的 sql 查询一页文章）。
     */
    public Result getIndexData();

    /**
     * 获取主页数据（分页版）：一页文章 + 点击量前十的文章。
     */
    public Result getIndexData(PageParams pageParams);

    /**
     * 分页查询文章（主页使用，返回文章摘要）。
     */
    public Result getAPageOfArticle(PageParams pageParams);

    /**
     * 按标题、发布时间查询文章。
     */
    public Result articleSearch(ArticleSearch articleSearch);
}
