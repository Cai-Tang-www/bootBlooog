package llp.spring.tools;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分页参数类：page 为页号（从 1 开始），rows 为每页记录数，total 为符合条件的记录总数。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageParams {
    // 页号
    private Long page = 1L;
    // 每页行数
    private Long rows = 2L;
    // 总记录数，由服务器端查询后回填，供客户端分页组件使用
    private Long total;
    private boolean ascending;
}
