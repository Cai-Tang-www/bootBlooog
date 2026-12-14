package llp.spring.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import llp.spring.entity.Article;
import llp.spring.entity.vo.ArticleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文章 Mapper，继承 BaseMapper 获得 MyBatis-Plus 提供的通用 CRUD 方法。
 * 其中 getAPage 的 SQL 写在 resources/mapper/ArticleMapper.xml 中，其余方法使用注解。
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {

    /**
     * 查询一页文章，对应 ArticleMapper.xml 中 id 为 getAPage 的 sql 语句，
     * 因为 sql 在 xml 中，此处不需要写注解。
     *
     * @param offset 查询偏移量，从 0 开始
     * @param size   返回几条数据
     */
    List<Article> getAPage(@Param("offset") long offset, @Param("size") long size);

    /**
     * 多表查询：除文章表外，还要查询 t_statistic 表的 hits 字段。
     * 其中 "ew" 是固定写法，不能改变；${ew.customSqlSegment} 会被替换成
     * Wrapper 条件构造器生成的完整条件 SQL 片段（含 where 与 order by）。
     *
     * @param page    分页对象（页码、每页记录数）
     * @param wrapper 条件构造器
     */
    @Select("<script>"
            + "SELECT t_article.id, t_article.title, t_article.created AS createDate, "
            + "t_article.categories, t_statistic.hits, t_article.state, t_article.revision, t_article.due "
            + "FROM t_article, t_statistic "
            + "${ew.customSqlSegment}"
            + "</script>")
    IPage<ArticleVO> getAPageOfArticleVO(IPage<ArticleVO> page, @Param("ew") Wrapper wrapper);

    /**
     * 分页查询文章（主页使用），返回完整的文章对象，供主页显示标题图片、发布时间与摘要。
     */
    @Select("<script>"
            + "SELECT t_article.id, t_article.title, t_article.content, t_article.created, "
            + "t_article.categories, t_article.thumbnail "
            + "FROM t_article "
            + "${ew.customSqlSegment}"
            + "</script>")
    IPage<Article> getAPageOfArticle(IPage<Article> page, @Param("ew") Wrapper wrapper);

    /**
     * 按标题、发布时间查询文章。本实验不需要查出全部字段，尤其是不需要查出文章内容。
     */
    @Select("<script>"
            + "SELECT t_article.id, t_article.categories, t_article.title, "
            + "t_article.created AS createDate,t_article.tags,s.hits,s.comments_num "
            + "FROM t_article JOIN t_statistic s ON s.article_id=t_article.id "
            + "${ew.customSqlSegment}"
            + "</script>")
    IPage<ArticleVO> articleSearch(IPage<ArticleVO> page, @Param("ew") Wrapper wrapper);
}
