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
        private final boolean status;
        private final String message;
        private final Object data;

        public ErrorBody(boolean status, String message, Object data) {
            this.status = status;
            this.message = message;
            this.data = data;
        }
        public boolean getStatus() { return status; }
        public String getMessage() { return message; }
        public Object getData() { return data; }
    }

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException ex) throws IOException {

        logger.warn("[AUTH] ENTRYPOINT 401 for URI='{}' type='{}'", req.getRequestURI(), ex.getClass().getSimpleName());

        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");

        // optional hardening
        res.setHeader("Cache-Control", "no-store");
        res.setHeader("Pragma", "no-cache");

        // mapper.writeValue(res.getWriter(), new ErrorBody("UNAUTHORIZED", "FAIL", "Unauthorized"));
        mapper.writeValue(res.getWriter(), new ErrorBody(false, "User is not logged in", null));
    }
}
