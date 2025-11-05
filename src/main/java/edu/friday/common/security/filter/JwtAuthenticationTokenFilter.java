package edu.friday.common.security.filter;

import com.alibaba.fastjson2.JSON;
import edu.friday.common.result.RestResult;
import edu.friday.common.security.LoginUser;
import edu.friday.common.security.SecurityUtils;
import edu.friday.common.security.service.TokenService;
import edu.friday.utils.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@Component
public class JwtAuthenticationTokenFilter extends OncePerRequestFilter {


    @Resource
    private TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 排除登录接口
        if ("/login".equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        // 从请求头中获取 Token
        LoginUser loginUser = tokenService.getLoginUser(request);

        // 如果用户未登录，返回 401
        if (loginUser == null) {
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        // 验证 Token
        try {
            tokenService.verifyToken(loginUser);
        } catch (Exception e) {
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token 无效");
            return;
        }

        // 设置用户认证信息
        if (SecurityUtils.getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    loginUser, null, loginUser.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 检查用户是否有权限
//        if (!hasPermission(loginUser, request)) {
//            sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "无权访问");
//            return;
//        }
        // 检查用户是否有权限
        if (!hasPermission(loginUser, request)) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);

            // 使用封装的 RestResult 返回错误信息
            PrintWriter out = response.getWriter();
            out.write(JSON.toJSONString(RestResult.error(HttpServletResponse.SC_FORBIDDEN, "无权访问")));
            out.flush();
            out.close();
            return;
        }


        // 放行请求
        filterChain.doFilter(request, response);
    }

    /**
     * 检查用户是否有权限
     */
    private boolean hasPermission(LoginUser loginUser, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        //如果用户是admin，直接放行
        if (loginUser.getUser().isAdmin()) {
            return true;
        }

        return loginUser.getPermissions() != null && loginUser.getPermissions().contains(requestURI);
    }

    /**
     * 返回错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\": " + statusCode + ", \"message\": \"" + message + "\"}");
    }


}
