package com.mapit.sup.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);
    private final ObjectMapper mapper = new ObjectMapper();

    static class ErrorBody {
        private final String messageCode;
        private final String status;
        private final String message;

        public ErrorBody(String messageCode, String status, String message) {
            this.messageCode = messageCode;
            this.status = status;
            this.message = message;
        }
        public String getMessageCode() { return messageCode; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {

        // Log internally (don’t send ex.getMessage to client)
        logger.warn("[AUTH] ENTRYPOINT 401 for URI='{}' type='{}'", req.getRequestURI(), ex.getClass().getSimpleName());

        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");

        // optional hardening
        res.setHeader("Cache-Control", "no-store");
        res.setHeader("Pragma", "no-cache");

        mapper.writeValue(res.getWriter(), new ErrorBody("UNAUTHORIZED", "FAIL", "Unauthorized"));
    }
}
