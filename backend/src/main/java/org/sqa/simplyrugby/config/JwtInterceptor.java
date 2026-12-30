package org.sqa.simplyrugby.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.sqa.simplyrugby.common.ResultCode;
import org.sqa.simplyrugby.exception.ApiException;
import org.sqa.simplyrugby.util.JwtUtil;
import org.sqa.simplyrugby.util.UserContext;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Release the OPTIONS request
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Obtain the token from the request header
        String token = request.getHeader("Authorization");
        
        // If there is no Authorization information in the request header, an exception will be thrown directly
        if (!StringUtils.hasText(token)) {
            throw new ApiException(ResultCode.UNAUTHORIZED);
        }
        
        // If the token begins with "Bearer ", remove this prefix
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Verify whether the token is valid
        if (!jwtUtil.validateToken(token)) {
            throw new ApiException(ResultCode.UNAUTHORIZED);
        }
        
        // Parse the token and store the user information to ThreadLocal
        UserContext userContext = jwtUtil.getUserContextFromToken(token);
        UserContext.setUser(userContext);
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // Clean up ThreadLocal after the request ends
        UserContext.clear();
    }
} 