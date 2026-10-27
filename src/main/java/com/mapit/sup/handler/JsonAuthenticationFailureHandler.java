package com.mapit.sup.handler;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.mapit.sup.trade.dto.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JsonAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(JsonAuthenticationFailureHandler.class);
    private final ObjectMapper mapper = new ObjectMapper();


    @Override
    public void onAuthenticationFailure(HttpServletRequest req, HttpServletResponse res,
                                        org.springframework.security.core.AuthenticationException ex)
            throws IOException {

        // Never send ex.getMessage() to client
        // Log internally for debugging
        logger.warn("[AUTH] LOGIN FAILED: {}", ex.getClass().getSimpleName());

        int status;
        ApiResponse<Object> body;

        if (ex instanceof AuthenticationServiceException &&
                "INVALID_LOGIN_PAYLOAD".equalsIgnoreCase(ex.getMessage())) {

            status = HttpServletResponse.SC_BAD_REQUEST;
            body = new ApiResponse<>(false, "Invalid login payload", null);

        } else {
            status = HttpServletResponse.SC_UNAUTHORIZED;
            body = new ApiResponse<>(false, "Invalid username or password", null);
        }

        res.setStatus(status);
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");

        mapper.writeValue(res.getWriter(), body);
    }
}
