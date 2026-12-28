package com.seaman.interceptor;

import com.seaman.constant.AppSys;
import com.seaman.utils.HttpsUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.UUID;

/**
 *  this default interceptor first validate common header.
 */
@Component
@RequiredArgsConstructor
public class APIInterceptor implements HandlerInterceptor {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final HttpsUtils httpsUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // Mark trace id
        request.setAttribute(AppSys.TRACE_ID, UUID.randomUUID().toString().toLowerCase());

        // Mark time api start
        long startTime = Instant.now().toEpochMilli();
        request.setAttribute(AppSys.API_EXECUTIME, startTime);

        // Get client ip
        request.setAttribute(AppSys.CLIENT_IP, httpsUtils.getClientIp(request));

        String language = request.getHeader(AppSys.HEADER_LANGUAGE);
        request.setAttribute(AppSys.LANGUAGE, language == null || language.isBlank() ? AppSys.LANG_TH : language);

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, @Nullable ModelAndView modelAndView) throws Exception {

        // Mark log response

        // Mark time api end.
        long startTime = (Long)request.getAttribute(AppSys.API_EXECUTIME);
        long endTime = Instant.now().toEpochMilli();
        long timeElapsed = endTime - startTime;
        log.info("Service process ended, Path name : {} , Using time : {} (ms).", request.getRequestURI(), timeElapsed);
    }

}
