package llp.spring.controller;

import llp.spring.entity.Article;
import llp.spring.service.ArticleService;
import llp.spring.tools.ArticleSearch;
import llp.spring.tools.PageParams;
import llp.spring.tools.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Autowired
    private ArticleService articleService;

    /**
     * 添加和修改文章功能整合在一块，用 type 来区分：add 表示添加文章，edit 表示修改文章。
     */
    @PostMapping("/publishArticle")
    public Object publishArticle(String type, @RequestBody Article article, Boolean detail) {
        try {
            if ("add".equals(type)) {
                Article saved=articleService.publish(article);
                if(Boolean.TRUE.equals(detail))return Result.of(saved);
                return "添加成功！";
            } else if ("edit".equals(type)) {
                Article saved=articleService.update(article);
                if(Boolean.TRUE.equals(detail))return Result.of(saved);
                return "修改成功！";
            }
            return "参数错误：type 只能是 add 或 edit";
        } catch (Exception e) {
            e.printStackTrace();
            if(Boolean.TRUE.equals(detail))return new Result(false,e.getMessage());
            return "添加或修改失败：" + e.getMessage();
        }
    }

    @PostMapping("/upload")
    public Result upLoad(MultipartFile file) {
        Result result = new Result();
        try {
            String url = articleService.upload(file);
            result.getMap().put("url", url);
        } catch (Exception e) {
            result.setErrorMessage("上传失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 查询一篇文章及其全部评论。
     */
    @PostMapping("/getArticleAndCommentByArticleId")
    public Result getArticleCommentByArticleId(Integer articleId) {
        Result result = new Result();
        try {
            result = articleService.getArticleAndCommentByArticleId(articleId);
        } catch (Exception e) {
            result.setErrorMessage("查询文章失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 查询一篇文章及其第一页评论。
     */
    @PostMapping("/getArticleAndFirstPageCommentByArticleId")
    public Result getArticleAndFirstPageCommentByArticleId(Integer articleId,
                                                           @RequestBody(required = false) PageParams pageParams) {
        if (pageParams == null) {
            pageParams = new PageParams();
        }
        Result result = new Result();
        try {
            result = articleService.getArticleAndFirstPageCommentByArticleId(articleId, pageParams);
        } catch (Exception e) {
            result.setErrorMessage("查询文章失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 分页查询文章列表（文章管理页使用）。
     */
    @PostMapping("/getAPageOfArticleVO")
    public Result getAPageOfArticleVO(@RequestBody PageParams pageParams, String type) {
        // 没有传 type 时按文章 id 排序，保证文章管理页的行为不变
        if (type == null || type.isBlank()) {
            type = "id";
        }
        Result result = new Result();
        try {
            result = articleService.getAPageOfArticleVO(pageParams, type);
        } catch (Exception e) {
            result.setErrorMessage("查询文章失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 主页打开时调用（实验（二）使用 xml 中的 sql 查询一页文章）。
     */
    @PostMapping("/getIndexData")
    public Result getIndexData() {
        Result result = new Result();
        try {
            result = articleService.getIndexData();
        } catch (Exception e) {
            result.setErrorMessage("获取数据失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 主页打开时或从文章页返回主页时调用（需要恢复之前的页码）。
     */
    @PostMapping("/getIndexData1")
    public Result getIndexData1(@RequestBody PageParams pageParams) {
        Result result = new Result();
        try {
            result = articleService.getIndexData(pageParams);
        } catch (Exception e) {
            result.setErrorMessage("获取数据失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 主页通过分页组件查询时调用。
     */
    @PostMapping("/getAPageOfArticle")
    public Result getAPageOfArticle(@RequestBody PageParams pageParams) {
        Result result = new Result();
        try {
            result = articleService.getAPageOfArticle(pageParams);
        } catch (Exception e) {
            result.setErrorMessage("查询文章失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 按标题、发布时间查询文章。
     */
    @PostMapping("/articleSearch")
    public Result articleSearch(@RequestBody ArticleSearch articleSearch) {
        Result result = new Result();
        try {
            result = articleService.articleSearch(articleSearch);
        } catch (Exception e) {
            result.setErrorMessage("获取数据失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 按 id 查询一篇文章，供编辑文章时回填数据。
     */
    @PostMapping("/selectById")
    public Result selectById(Integer id,jakarta.servlet.http.HttpServletRequest request) {
        Result result = new Result();
        try {
            Article article = articleService.selectById(id);
            if(article!=null && !"published".equals(article.getState()) && !request.isUserInRole("admin"))
                return new Result(false,"文章暂不可见");
            result.getMap().put("article", article);
        } catch (Exception e) {
            result.setErrorMessage("查询失败！");
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 删除文章。
     */
    @PostMapping("/deleteById")
    public Result deleteById(Integer id) {
        Result result = new Result();
        try {
            articleService.deleteById(id);
        } catch (Exception e) {
            result.setErrorMessage("删除失败！");
            e.printStackTrace();
        }
        return result;
    }
}
