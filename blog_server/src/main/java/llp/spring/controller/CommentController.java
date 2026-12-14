package llp.spring.controller;

import llp.spring.entity.Comment;
import llp.spring.entity.dto.UserDTO;
import llp.spring.service.ICommentService;
import llp.spring.tools.PageParams;
import llp.spring.tools.Result;
import llp.spring.tools.Tools;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private ICommentService commentService;

    /**
     * 分页查询某篇文章的评论，用于鼠标滚轮分页显示评论。
     */
    @PostMapping("/getPageCommentByArticleId")
    public Result getPageCommentByArticleId(Integer articleId,
                                            @RequestBody(required = false) PageParams pageParams) {
        if (pageParams == null) {
            pageParams = new PageParams();
        }
        Result result = new Result();
        try {
            result = commentService.getPageCommentByArticleId(articleId, pageParams);
        } catch (Exception e) {
            result.setErrorMessage("查询评论失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 添加评论，并把新评论返回客户端，用于显示新评论及其作者。
     * 登录成功后 Security 会把当前用户保存到 session 中，这里取出用户名作为评论作者。
     */
    @PostMapping("/insert")
    public Result insert(HttpServletRequest request, @RequestBody Comment comment) {
        Result result = new Result();
        try {
            Object user = request.getSession().getAttribute("user");
            if (user instanceof UserDTO userDTO) {
                // 评论作者取当前登录用户的用户名
                comment.setAuthor(userDTO.getUsername());
            } else {
                comment.setAuthor("匿名用户");
            }
            comment.setCreated(Tools.dateToLocalDate(new Date()));
            Comment savedComment = commentService.insert(comment);
            result.getMap().put("comment", savedComment);
            result.setMsg("添加评论成功！");
        } catch (Exception e) {
            result.setErrorMessage(e instanceof IllegalArgumentException?e.getMessage():"添加评论失败！");
            e.printStackTrace();
        }
        return result;
    }

    @org.springframework.web.bind.annotation.GetMapping("/replies")
    public Result replies(int id,long page){return commentService.replies(id,page);}

    @PostMapping("/remove")
    public Result remove(int id,java.security.Principal actor){
        commentService.removeComments(java.util.List.of(id),actor.getName());
        return new Result();
    }
}
