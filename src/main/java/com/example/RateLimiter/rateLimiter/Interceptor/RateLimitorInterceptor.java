package com.example.RateLimiter.rateLimiter.Interceptor;

import com.example.RateLimiter.rateLimiter.Service.RateLimitorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;

@Component
public class RateLimitorInterceptor implements HandlerInterceptor {

    @Autowired
    private RateLimitorService rateLimitorService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
//        return HandlerInterceptor.super.preHandle(request, response, handler);
//        System.out.println("HELLO");
        int userId = request.getIntHeader("userId");
        LocalDateTime currentTime = LocalDateTime.now();

        if(userId == -1 ){
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            String json = """
                    {
                      "message" : "invalid token/userId",
                      "status" : 401
                    }
                    """;
            response.getWriter().write(json);
            return false;
        }

        if(!rateLimitorService.canPass(userId,currentTime)){
            response.setStatus(429);
            response.setContentType("application/json");
            String json = """
                    {
                      "message" : "too many requests",
                      "status" : 429
                    }
                    """;
            response.getWriter().write(json);
            return false;
        }
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}

