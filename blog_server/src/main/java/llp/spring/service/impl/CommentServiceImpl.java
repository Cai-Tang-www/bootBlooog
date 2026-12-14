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

    @Override
    public Result getPageCommentByArticleId(Integer articleId, PageParams pageParams) {
        // 查询条件构造器 QueryWrapper：以 Java 代码方式设置查询条件
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("article_id", articleId);              // eq 表示相等，字段名是表的字段名，不是实体类的属性名
        wrapper.orderBy(true, false, "id");               // 排序，false 表示降序

        // 创建分页对象（1 表示第一页，2 表示每页记录数为 2）
        Page<Comment> page = new Page<>(pageParams.getPage(), pageParams.getRows());
        Page<Comment> aPage = commentMapper.selectPage(page, wrapper);   // 按条件进行分页查询
        Result result = new Result();
        result.getMap().put("comments", aPage.getRecords());
        return result;
    }

    @Override
    public Comment insert(Comment comment) {
        // 添加数据后，comment 对象会对应新增的记录（含自增主键）
        commentMapper.insert(comment);
        return comment;
    }
}
