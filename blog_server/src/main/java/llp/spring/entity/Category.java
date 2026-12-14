package llp.spring.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("t_category")
public class Category implements java.io.Serializable {
    @TableId(type=IdType.AUTO)
    private Integer id;
    private String name;
}
