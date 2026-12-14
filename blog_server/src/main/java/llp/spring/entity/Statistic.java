package llp.spring.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章统计数据实体类，对应 t_statistic 表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_statistic")
public class Statistic {
    @TableId(type = IdType.AUTO)
    private Integer id;
    // 文章 id
    private Integer articleId;
    // 浏览量
    private Integer hits;
    // 评论数
    private Integer commentsNum;
}
