package llp.spring.config.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import llp.spring.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.HashSet;

@RequiredArgsConstructor
class AccountFilter extends OncePerRequestFilter {
    private final UserMapper users;

    @Override
    protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
            throws IOException,ServletException {
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth!=null && auth.getPrincipal() instanceof org.springframework.security.core.userdetails.UserDetails principal){
            var roles=new HashSet<>(users.findAuthorityByName(principal.getUsername()));
            var previous=auth.getAuthorities().stream().map(a->a.getAuthority()).toList();
            if(users.findByNameWithValid(principal.getUsername())==null||!roles.equals(new HashSet<>(previous))){
                SecurityContextHolder.clearContext();
                if(req.getSession(false)!=null)req.getSession(false).invalidate();
            }
        }
        chain.doFilter(req,res);
    }
}
