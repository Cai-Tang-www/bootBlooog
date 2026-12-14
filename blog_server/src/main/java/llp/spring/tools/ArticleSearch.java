package llp.spring.tools;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章查询参数：把查询条件和分页参数一起提交给服务器。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSearch {
    // 查询条件
    private ArticleCondition articleCondition;
    // 分页参数
    private PageParams pageParams;
}
