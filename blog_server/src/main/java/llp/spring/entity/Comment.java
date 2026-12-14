package llp.spring.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * <p>
 * 评论表 t_comment 对应的实体类，由 MyBatis-Plus 代码生成器生成，
 * 生成后包名改为 llp.spring.entity。
 * </p>
 *
 * @author Baomidou
 * @since 2026-12-03
 */
@Getter
@Setter
@ToString
@TableName("t_comment")
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评论id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联的文章id
     */
    private Integer articleId;

    /**
     * 评论时间
     */
    private LocalDate created;

    /**
     * 评论用户登录的ip地址
     */
    private String ip;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论状态
     */
    private String status;

    /**
     * 评论用户用户名
     */
    private String author;
    private Integer parentId;
    private String replyTo;
    @com.baomidou.mybatisplus.annotation.TableField(exist=false)
    private Integer replyCount;
    @com.baomidou.mybatisplus.annotation.TableField(exist=false)
    private String avatar;
}
