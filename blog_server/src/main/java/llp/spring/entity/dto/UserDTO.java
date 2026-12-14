package llp.spring.entity.dto;

import llp.spring.entity.User;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 用户 DTO：包含用户信息和该用户拥有的权限。
 * 为了安全，DTO 中没有密码属性，返回给客户端的数据里不会出现密码。
 */
@Data
public class UserDTO {
    private Integer id;

    private String username;

    private String email;

    private Boolean valid;

    // 权限（角色），如 ROLE_admin、ROLE_common
    private List<String> authorities;

    /**
     * 将 DTO 对象转换为实体类对象。
     */
    public static void dtoToEntity(UserDTO dto, User entity) {
        // 复制同名的属性值
        BeanUtils.copyProperties(dto, entity);
    }

    /**
     * 将实体类对象转换为 DTO 对象。
     */
    public static UserDTO entityToDto(User entity) {
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
    private String nickname, avatar, bio;
}
