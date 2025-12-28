package com.owen.bankappbackend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class LoggingFilter extends OncePerRequestFilter {

    private static final org.slf4j.Logger requestLogger =
            org.slf4j.LoggerFactory.getLogger("REQUEST_LOGGER");

    private static final org.slf4j.Logger responseLogger =
            org.slf4j.LoggerFactory.getLogger("RESPONSE_LOGGER");

    // Max payload to cache (1 MB)
    private static final int MAX_PAYLOAD_LENGTH = 1024 * 1024;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Wrap request and response
        ContentCachingRequestWrapper requestWrapper =
                new ContentCachingRequestWrapper(request, MAX_PAYLOAD_LENGTH);
        ContentCachingResponseWrapper responseWrapper =
                new ContentCachingResponseWrapper(response);

        // Proceed with the filter chain
        filterChain.doFilter(requestWrapper, responseWrapper);

        // Log request body safely
        String requestBody = getContentAsString(
                requestWrapper.getContentAsByteArray(),
                requestWrapper.getCharacterEncoding()
        );

        requestLogger.info("METHOD={} URI={} BODY={}",
                request.getMethod(),
                request.getRequestURI(),
                requestBody);

        // Log response body safely
        String responseBody = getContentAsString(
                responseWrapper.getContentAsByteArray(),
                responseWrapper.getCharacterEncoding()
        );

        responseLogger.info("STATUS={} BODY={}",
                response.getStatus(),
                responseBody);

        // Copy body back to response
        responseWrapper.copyBodyToResponse();
    }

    /**
     * Safely convert byte array to string with fallback encoding.
     */
    private String getContentAsString(byte[] buf, String charsetName) {
        if (buf == null || buf.length == 0) {
            return "";
        }
        try {
            return new String(buf, (charsetName != null ? charsetName : StandardCharsets.UTF_8).toString());
        } catch (Exception e) {
            return "[unknown]";
        }
    }
}



// ******** For Windows Uncomment This ********

//package com.owen.bankappbackend.config;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.jspecify.annotations.NonNull;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//import org.springframework.web.util.ContentCachingRequestWrapper;
//import org.springframework.web.util.ContentCachingResponseWrapper;
//
//import java.io.IOException;
//
//@Component
//public class LoggingFilter extends OncePerRequestFilter {
//
//    private static final Logger requestLogger =
//            LoggerFactory.getLogger("REQUEST_LOGGER");
//
//    private static final Logger responseLogger =
//            LoggerFactory.getLogger("RESPONSE_LOGGER");
//
//    @Override
//    protected void doFilterInternal(
//            @NonNull HttpServletRequest request,
//            @NonNull HttpServletResponse response,
//            FilterChain filterChain
//    ) throws ServletException, IOException {
//
//        ContentCachingRequestWrapper requestWrapper =
//                new ContentCachingRequestWrapper(request, 1024 * 1024);
//        ContentCachingResponseWrapper responseWrapper =
//                new ContentCachingResponseWrapper(response);
//
//        filterChain.doFilter(requestWrapper, responseWrapper);
//
//        String requestBody = new String(
//                requestWrapper.getContentAsByteArray(),
//                request.getCharacterEncoding()
//        );
//
//        String responseBody = new String(
//                responseWrapper.getContentAsByteArray(),
//                response.getCharacterEncoding()
//        );
//
//        requestLogger.info(
//                "METHOD={} URI={} BODY={}",
//                request.getMethod(),
//                request.getRequestURI(),
//                requestBody
//        );
//
//        responseLogger.info(
//                "STATUS={} BODY={}",
//                response.getStatus(),
//                responseBody
//        );
//
//        responseWrapper.copyBodyToResponse();
//    }
//}

