package llp.spring.entity.vo;

import lombok.Data;

import java.util.Date;

/**
 * 文章列表的 VO 类：只封装文章管理列表页需要显示的字段，
 * 其中 hits 来自 t_statistic 表，用于保存多表查询的结果。
 */
@Data
public class ArticleVO {
    // 文章 id
    private Integer id;
    // 文章标题
    private String title;
    // 文章创建时间
    private Date createDate;
    // 文章分类
    private String categories;
    // 浏览量，来自 t_statistic 表
    private Integer hits;
    private String state;
    private Integer revision;
    private Integer commentsNum;
    private String tags;
    private Date due;

}
