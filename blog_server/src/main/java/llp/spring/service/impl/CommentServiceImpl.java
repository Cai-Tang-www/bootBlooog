package llp.spring.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import llp.spring.entity.Comment;
import llp.spring.mapper.CommentMapper;
import llp.spring.service.ICommentService;
import llp.spring.tools.PageParams;
import llp.spring.tools.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 评论业务实现类，继承 ServiceImpl 后可直接使用 BaseMapper 中的通用方法。
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired private llp.spring.mapper.ReaderMapper reader;
    @Autowired private llp.spring.mapper.PublicationMapper articles;
    @Autowired private llp.spring.mapper.UserMapper users;

    @Override
    public void decorate(java.util.List<Comment> comments){
        for(Comment c:comments){
            if(c.getParentId()==null)c.setReplyCount(commentMapper.countReplies(c.getId()));
            var author=users.findByName(c.getAuthor());
            if(author!=null)c.setAvatar(author.getAvatar());
        }
    }
    @Override
    public Result replies(int id,long page){
        Comment root=commentMapper.selectById(id);
        if(root==null||articles.visible(root.getArticleId())==0)return new Result(false,"评论不存在");
        var rows=commentMapper.selectPage(new Page<Comment>(page,5),new QueryWrapper<Comment>().eq("parent_id",id).orderByAsc("id"));
        decorate(rows.getRecords());
        return Result.of(rows.getRecords());
    }
    @Override
    @org.springframework.transaction.annotation.Transactional
    public void removeComments(java.util.List<Integer> ids,String owner){
        for(int id:ids){
            Comment comment=commentMapper.selectById(id);
            if(comment==null)continue;
            if(owner!=null&&!owner.equals(comment.getAuthor()))throw new IllegalArgumentException("仅可删除自己的评论");
            articles.lock(comment.getArticleId());
            commentMapper.delete(new QueryWrapper<Comment>().eq("id",id).or().eq("parent_id",id));
            commentMapper.recount(comment.getArticleId());
        }
    }
    @Override
    public Result getPageCommentByArticleId(Integer articleId, PageParams pageParams) {
        // 查询条件构造器 QueryWrapper：以 Java 代码方式设置查询条件
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        if(articles.visible(articleId)==0)return new Result(false,"文章暂不可见");
        wrapper.isNull("parent_id");
        wrapper.eq("article_id", articleId);              // eq 表示相等，字段名是表的字段名，不是实体类的属性名
        wrapper.orderBy(true, pageParams.isAscending(), "id");               // 排序，false 表示降序

        // 创建分页对象（1 表示第一页，2 表示每页记录数为 2）
        Page<Comment> page = new Page<>(pageParams.getPage(), pageParams.getRows());
        Page<Comment> aPage = commentMapper.selectPage(page, wrapper);   // 按条件进行分页查询
        Result result = new Result();
        decorate(aPage.getRecords());
        result.getMap().put("comments", aPage.getRecords());
        return result;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Comment insert(Comment comment) {
        var article=articles.lock(comment.getArticleId());
        if(article==null||!"published".equals(article.getState())||!Boolean.TRUE.equals(article.getAllowComment()))
            throw new IllegalArgumentException("文章不可评论");
        if(comment.getContent()==null||comment.getContent().isBlank()||comment.getContent().length()>2000)
            throw new IllegalArgumentException("请填写 1 至 2000 字评论");
        comment.setId(null);
        comment.setStatus("approved");
        comment.setReplyTo(null);
        if(comment.getParentId()!=null){
            Comment target=commentMapper.selectById(comment.getParentId());
            if(target==null||!target.getArticleId().equals(comment.getArticleId()))throw new IllegalArgumentException("回复对象无效");
            comment.setReplyTo(target.getAuthor());
            comment.setParentId(target.getParentId()==null?target.getId():target.getParentId());
            if(!target.getAuthor().equals(comment.getAuthor()))
                reader.reply(target.getAuthor(),comment.getAuthor()+" 回复了你的评论",comment.getContent(),article.getId());
        }
        // 添加数据后，comment 对象会对应新增的记录（含自增主键）
        commentMapper.insert(comment);
        commentMapper.recount(comment.getArticleId());
        decorate(java.util.List.of(comment));
        return comment;
    }
}
