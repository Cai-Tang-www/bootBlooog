package llp.spring.service;

import com.baomidou.mybatisplus.spring.service.IService;
import llp.spring.entity.Comment;
import llp.spring.tools.PageParams;
import llp.spring.tools.Result;

public interface ICommentService extends IService<Comment> {

    /**
     * 分页查询某篇文章的评论。
     */
    public Result getPageCommentByArticleId(Integer articleId, PageParams pageParams);

    /**
     * 添加评论，并返回新评论对象（含数据库生成的主键）。
     */
    public Comment insert(Comment comment);

    void removeComments(java.util.List<Integer> ids,String owner);
    Result replies(int id,long page);
    void decorate(java.util.List<Comment> comments);

}
