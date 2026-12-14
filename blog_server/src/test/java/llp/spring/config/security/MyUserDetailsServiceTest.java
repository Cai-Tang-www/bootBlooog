package llp.spring.config.security;

import llp.spring.entity.User;
import llp.spring.mapper.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * MyUserDetailsService 单元测试：验证用户名、密码与权限能否正确传给 Spring Security。
 */
@ExtendWith(MockitoExtension.class)
class MyUserDetailsServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private MyUserDetailsService myUserDetailsService;

    @Test
    @DisplayName("按用户名查到用户时，返回用户名、密码和权限")
    void loadUserByUsernameReturnsUserWithAuthorities() {
        User user = new User();
        user.setUsername("admin");
        user.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        when(userMapper.findByNameWithValid("admin")).thenReturn(user);
        when(userMapper.findAuthorityByName("admin")).thenReturn(Arrays.asList("ROLE_admin"));

        UserDetails userDetails = myUserDetailsService.loadUserByUsername("admin");

        assertEquals("admin", userDetails.getUsername());
        assertEquals("$2a$10$abcdefghijklmnopqrstuv", userDetails.getPassword());
        assertEquals(1, userDetails.getAuthorities().size());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_admin".equals(authority.getAuthority())));
    }

    @Test
    @DisplayName("按用户名查不到用户或用户已被禁用时，抛出 UsernameNotFoundException")
    void loadUserByUsernameThrowsWhenUserNotExists() {
        when(userMapper.findByNameWithValid("nobody")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class,
                () -> myUserDetailsService.loadUserByUsername("nobody"));
    }

    @Test
    @DisplayName("用户没有任何权限时，权限集合为空而不是 null")
    void loadUserByUsernameWithoutAuthorities() {
        User user = new User();
        user.setUsername("tom");
        user.setPassword("123456");
        when(userMapper.findByNameWithValid("tom")).thenReturn(user);
        when(userMapper.findAuthorityByName("tom")).thenReturn(Collections.emptyList());

        UserDetails userDetails = myUserDetailsService.loadUserByUsername("tom");

        assertTrue(userDetails.getAuthorities().isEmpty());
    }
}
