package llp.spring.config.security;

import llp.spring.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 为 Spring Security 提供数据库中的用户名、密码和权限，
 * 以便与客户端提交的用户名、密码进行匹配，并判断该用户是否有权限访问某个资源（网址）。
 */
@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override // 用于查找用户及其密码、权限等信息
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 此处有 2 个 User 类，注意区分：此处的 User 类为表示数据库 t_user 表的实体类
        llp.spring.entity.User user = userMapper.findByNameWithValid(username);

        if (null == user) {
            throw new UsernameNotFoundException(username);
        }

        // 查找用户拥有的权限（角色）
        List<String> authorityNames = userMapper.findAuthorityByName(username);
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        for (String authorityName : authorityNames) {
            authorities.add(new SimpleGrantedAuthority(authorityName));
        }

        // 此处的 User 类为 Security 的类
        return new User(user.getUsername(), user.getPassword(), authorities);
    }
}
