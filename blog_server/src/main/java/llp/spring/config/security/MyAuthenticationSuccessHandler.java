package llp.spring.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import llp.spring.entity.dto.UserDTO;
import llp.spring.mapper.UserMapper;
import llp.spring.tools.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 当用户验证成功后，Security 会自动执行其 onAuthenticationSuccess 方法。
 */
@Component
public class MyAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Override // 用户验证成功后执行
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String username = request.getParameter("username"); // 客户端传递过来的用户名
        UserDTO userDTO = UserDTO.entityToDto(userMapper.findByName(username));
        userDTO.setAuthorities(userMapper.findAuthorityByName(username));

        // 将用户数据保存到 session 中，后续控制器（如添加评论）可以取出当前登录用户
        request.getSession().setAttribute("user", userDTO);

        Result result = new Result();
        result.getMap().put("user", userDTO);

        // 返回数据给客户端，用于客户端路由跳转控制（如管理员只能访问某些功能）
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
