package edu.friday.config;

import com.alibaba.fastjson2.JSON;
import edu.friday.common.result.RestResult;
import edu.friday.common.security.LoginUser;
import edu.friday.common.security.filter.JwtAuthenticationTokenFilter;
import edu.friday.common.security.handle.AuthenticationEntryPointImpl;
import edu.friday.common.security.handle.CustomAuthenticationFailureHandler;
import edu.friday.common.security.service.TokenService;
import edu.friday.utils.http.ServletUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.annotation.Resource;

@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    //设置认证逻辑
    @Autowired
    private UserDetailsService userDetailsService;

    //认证失败处理类
    @Resource
    private AuthenticationEntryPointImpl unauthorizedHandler;

    @Resource
    private TokenService tokenService;

    @Resource
    private JwtAuthenticationTokenFilter jwtAuthenticationTokenFilter;

    @Autowired
    private CustomAuthenticationFailureHandler customAuthenticationFailureHandler;

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf().disable() // 禁用 CSRF
                .exceptionHandling().authenticationEntryPoint(unauthorizedHandler).and() // 设置认证失败处理类
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and() // 无状态会话
                .authorizeRequests() // 过滤请求
                .antMatchers("/login", "/profile/avatar/**").permitAll() // 允许匿名访问登录接口
                .antMatchers(
                        HttpMethod.GET,
                        "/*.html",
                        "/**/*.html",
                        "/**/*.css",
                        "/**/*.js"
                ).permitAll() // 允许匿名访问静态资源
                .antMatchers("/profile/**").permitAll() // 允许所有用户访问 /profile/**
                .anyRequest().authenticated() // 其他接口需要认证
                .and()
                .formLogin()
                    .loginProcessingUrl("/login") // 登录处理接口
                    .usernameParameter("username") // 确保与前端参数名称一致
                    .passwordParameter("password") // 确保与前端参数名称一致
                .successHandler(authenticationSuccessHandler()) // 登录成功处理器
                .failureHandler(customAuthenticationFailureHandler) // 登录失败处理器
                .and()
                .addFilterBefore(jwtAuthenticationTokenFilter, UsernamePasswordAuthenticationFilter.class) // 添加 JWT 过滤器
                .headers().frameOptions().sameOrigin(); // 启用 Frame Options
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(bCryptPasswordEncoder());
    }
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            // 登录成功后的逻辑
            String token = tokenService.createToken((LoginUser) authentication.getPrincipal());
            RestResult restResult = new RestResult();
            restResult.put("token", token);
            restResult.put("code", 200);
            restResult.put("msg", "登录成功！");
            ServletUtils.renderString(response, JSON.toJSONString(restResult));
        };
    }


}
