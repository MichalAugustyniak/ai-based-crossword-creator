package com.aibasedcrosswordcreator.starter.logging;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;

public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    private static final String START_TIME = "requestStartTime";
    private static final String REQUEST_URI = "requestUri";

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        long startTime = System.currentTimeMillis();

        MDC.put(START_TIME, String.valueOf(startTime));
        MDC.put(REQUEST_URI, request.getRequestURI());

        log.info(
                "Request URI: {} | Method: {} | Start Time: {}",
                request.getRequestURI(),
                request.getMethod(),
                startTime
        );

        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception ex
    ) {
        try {
            String startTimeValue = MDC.get(START_TIME);

            if (startTimeValue != null) {
                long duration =
                        System.currentTimeMillis() - Long.parseLong(startTimeValue);

                log.info(
                        "Response Status: {} | Request URI: {} | Duration: {} ms",
                        response.getStatus(),
                        request.getRequestURI(),
                        duration
                );
            }
        } finally {
            MDC.remove(START_TIME);
            MDC.remove(REQUEST_URI);
        }
    }
}
