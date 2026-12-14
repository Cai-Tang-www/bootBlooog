package llp.spring.tools;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章查询条件：可以根据文章标题、发布时间（时间段）查询文章。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCondition {
    // 文章标题
    private String title;
    // 开始日期。@JsonFormat 保证客户端传来的日期字符串能正确转换成日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String startDate;
    // 结束日期
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String endDate;
    private String categories;
    private java.util.List<String> tags;
    private boolean body;
    private Integer minHits, maxHits, minComments, maxComments;
    private String order;

}
