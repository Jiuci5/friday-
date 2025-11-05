package edu.friday.common.security.handle;

import com.alibaba.fastjson2.JSON;
import edu.friday.common.constant.HttpStatus;
import edu.friday.common.result.RestResult;
import edu.friday.utils.http.ServletUtils;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException e) {
        int code = HttpStatus.BAD_METHOD;
        String msg = "用户名或密码不正确";
        ServletUtils.renderString(response, JSON.toJSONString(RestResult.error(code, msg)));
    }
}
