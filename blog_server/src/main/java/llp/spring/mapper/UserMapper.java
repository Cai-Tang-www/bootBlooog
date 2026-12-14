package llp.spring.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import llp.spring.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户 Mapper，除通用 CRUD 外，还需要按用户名查询用户及其权限，供 Spring Security 使用。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 按用户名查询用户（登录时使用，不校验 valid 字段）。
     */
    @Select("SELECT * FROM t_user WHERE username=#{username}")
    User findByName(@Param("username") String username);

    /**
     * 根据用户名查询未被禁用的用户信息，Security 登录验证时使用。
     */
    @Select("SELECT * FROM t_user WHERE username=#{username} and valid=1")
    User findByNameWithValid(@Param("username") String username);

    /**
     * 根据用户名查询用户拥有的权限（t_authority 表中的 authority）。
     * 涉及 3 张表：t_user、t_authority 和 t_user_authority。
     */
    @Select("select a.authority from t_user u, t_authority a, " +
            "t_user_authority ua where ua.user_id=u.id " +
            "and ua.authority_id=a.id and u.username=#{username}")
    List<String> findAuthorityByName(@Param("username") String username);
}
