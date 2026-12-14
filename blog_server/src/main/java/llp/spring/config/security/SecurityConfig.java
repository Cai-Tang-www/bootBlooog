package llp.spring.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import llp.spring.tools.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.http.MediaType;

/**
 * 权限配置：配置访问资源的权限、登入与登出时的设置。
 * <p>
 * 说明：本文档示例基于 Spring Security 5 的 WebSecurityConfigurerAdapter，
 * 本项目使用的 Spring Boot 3.4 对应 Spring Security 6，该类已被移除，
 * 因此改为用 SecurityFilterChain Bean 的方式完成同样的配置，配置内容与文档一致。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // 启用方法级别的权限验证
public class SecurityConfig {

    @Autowired
    private MyUserDetailsService myUserDetailsService;

    @Autowired
    private MyAuthenticationFailureHandler myAuthenticationFailureHandler;

    @Autowired
    private MyAuthenticationSuccessHandler myAuthenticationSuccessHandler;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 密码编码器：数据库中保存的是 BCrypt 加密后的密码，登录时用同一算法比对。
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 注销成功时返回 JSON，便于客户端根据结果清理状态并跳转。
     */
    private LogoutSuccessHandler logoutSuccessHandler() {
        return (request, response, authentication) -> {
            request.getSession().removeAttribute("user");
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(
                    new Result(true, "退出成功")));
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,llp.spring.mapper.UserMapper users) throws Exception {
        http.addFilterBefore(new AccountFilter(users),org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class)
                // 1、自定义用户访问控制
                .authorizeHttpRequests(auth -> auth
                        // 任意访问（不需要登录）：主页、查询、文章详情、评论查询、图片、登录与注销
                        .requestMatchers("/images/**", "/article/catalog", "/user/current", "/comment/replies", "/article/articleSearch", "/article/getIndexData1",
                                "/article/getAPageOfArticle", "/article/getIndexData",
                                "/article/getArticleAndFirstPageCommentByArticleId",
                                "/article/selectById", "/comment/getPageCommentByArticleId").permitAll()
                        // 管理员权限：删除、文章管理、上传、发布（修改）文章
                        .requestMatchers("/admin/**", "/article/deleteById", "/article/getAPageOfArticleVO",
                                "/article/upload", "/article/publishArticle",
                                "/article/updateArticle").hasRole("admin")
                        // 注册会员权限：添加评论
                        .requestMatchers("/comment/insert").hasRole("common")
                        .anyRequest().authenticated())
                // 2、自定义用户登录控制
                .formLogin(form -> form
                        .failureHandler(myAuthenticationFailureHandler)  // 权限验证失败的处理
                        .successHandler(myAuthenticationSuccessHandler)  // 权限验证成功的处理
                        .permitAll())                                     // 验证通过后可以访问任意
                // 3、注销用户
                .logout(logout -> logout
                        .logoutUrl("/logout")                            // 注销网址
                        .logoutSuccessHandler(logoutSuccessHandler())    // 注销用户成功时执行
                        .permitAll())
                // 未登录访问受限资源时返回 401，而不是跳转到默认登录页（本项目登录页由前端提供）
                .exceptionHandling(handler -> handler
                        .authenticationEntryPoint((request, response, exception) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(objectMapper.writeValueAsString(
                                    new Result(false, "请先登录！")));
                        })
                        .accessDeniedHandler((request, response, exception) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");
                            response.getWriter().write(objectMapper.writeValueAsString(
                                    new Result(false, "没有权限访问该资源！")));
                        }))
                // 禁用跨站 csrf 攻击防御（前后端分离，使用 Cookie 之外的会话方式）
                .csrf(AbstractHttpConfigurer::disable)
                // 防止错误：Refused to display in a frame because it set 'X-Frame-Options' to 'DENY'
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}
