package com.newapi.yzjs.aspect;




import com.newapi.yzjs.annotation.Log;
import com.newapi.yzjs.security.UserPrincipal;
import com.newapi.yzjs.util.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogAspect {

    @Pointcut("@annotation(com.newapi.yzjs.annotation.Log)")
    public void logPointcut() {
    }

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            recordLog(joinPoint, startTime, duration, result, exception);
        }
    }

    private void recordLog(ProceedingJoinPoint joinPoint, long startTime, long duration, Object result, Exception exception) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }

            HttpServletRequest request = attributes.getRequest();
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Log logAnnotation = method.getAnnotation(Log.class);

            String username = null;
            Integer userId = null;
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
                username = principal.getUsername();
                userId = principal.getId().intValue();
            }

            Map<String, Object> logInfo = new HashMap<>();
            logInfo.put("uri", request.getRequestURI());
            logInfo.put("method", request.getMethod());
            logInfo.put("ip", getClientIp(request));
            logInfo.put("duration", duration);
            logInfo.put("operation", logAnnotation.value());
            logInfo.put("className", signature.getDeclaringTypeName());
            logInfo.put("methodName", method.getName());

            if (logAnnotation.saveRequest()) {
                Object[] args = joinPoint.getArgs();
                String[] paramNames = signature.getParameterNames();
                Map<String, Object> params = new HashMap<>();
                for (int i = 0; i < args.length; i++) {
                    if (paramNames != null && i < paramNames.length) {
                        params.put(paramNames[i], args[i]);
                    }
                }
                logInfo.put("requestParams", JsonUtil.toJson(params));
            }

            if (logAnnotation.saveResponse() && result != null) {
                logInfo.put("response", JsonUtil.toJson(result));
            }

            if (exception != null) {
                logInfo.put("error", exception.getMessage());
            }

            log.info("Operation Log: {}", JsonUtil.toJson(logInfo));
        } catch (Exception e) {
            log.error("Failed to record log", e);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
