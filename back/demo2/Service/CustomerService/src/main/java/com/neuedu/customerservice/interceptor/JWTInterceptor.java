package com.neuedu.customerservice.interceptor;

import com.auth0.jwt.exceptions.AlgorithmMismatchException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neuedu.po.utils.CommonResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JWTInterceptor implements HandlerInterceptor {
    private static final ThreadLocal<Integer> currentUser = new ThreadLocal<>();
    private final RedisTemplate<String, Object> redisTemplate;

    public JWTInterceptor(@Qualifier("redisTemplate") RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public static Integer getCurrentUser() {
        return currentUser.get();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 打印请求信息
        System.out.println("Request Method: " + request.getMethod());
        System.out.println("Request URI: " + request.getRequestURI());

        // 允许OPTIONS请求通过
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 检查是否是登录请求
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/login")) {
            System.out.println("Login request detected, allowing access");
            return true;
        }

        // 获取token
        String token = request.getHeader("token");
        System.out.println("Current token: " + token);

        // 验证token
        try {
            DecodedJWT jwt = JWTUtil.verify(token);
            if (jwt == null) {
                throw new Exception("Invalid token");
            }

            // 从token中获取用户信息
            String username = jwt.getClaim("username").asString();
            String userId = jwt.getClaim("userId").asString();

            if (username == null || userId == null) {
                throw new Exception("Token missing required information");
            }

            // 检查Redis中是否存在该token
            String redisToken = (String) redisTemplate.opsForValue().get(username);
            if (redisToken == null) {
                throw new Exception("Token has expired");
            }

            if (!redisToken.equals(token)) {
                throw new Exception("Token has been invalidated by another login");
            }

            // 刷新token过期时间
            redisTemplate.opsForValue().set(username, token, 1440, java.util.concurrent.TimeUnit.MINUTES);

            // 存储当前用户ID
            currentUser.set(Integer.parseInt(userId));
            System.out.println("Token validated successfully for user: " + username);
            return true;

        } catch (TokenExpiredException e) {
            System.out.println("Token expired: " + e.getMessage());
            handleError(response, "Token has expired");
            return false;
        } catch (SignatureVerificationException e) {
            System.out.println("Token signature verification failed: " + e.getMessage());
            handleError(response, "Token signature verification failed");
            return false;
        } catch (AlgorithmMismatchException e) {
            System.out.println("Token algorithm mismatch: " + e.getMessage());
            handleError(response, "Token algorithm mismatch");
            return false;
        } catch (Exception e) {
            System.out.println("Token validation failed: " + e.getMessage());
            handleError(response, "Token validation failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理ThreadLocal
        currentUser.remove();
    }

    private void handleError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        CommonResult result = new CommonResult();
        result.setCode(401);
        result.setMsg(message);
        response.getWriter().write(new ObjectMapper().writeValueAsString(result));
    }
}
