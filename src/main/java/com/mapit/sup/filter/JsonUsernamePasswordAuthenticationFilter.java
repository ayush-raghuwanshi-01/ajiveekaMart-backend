package com.mapit.sup.filter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

public class JsonUsernamePasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private static final Logger logger = LoggerFactory.getLogger(JsonUsernamePasswordAuthenticationFilter.class);

    private final ObjectMapper mapper = new ObjectMapper();

    public JsonUsernamePasswordAuthenticationFilter(
            org.springframework.security.authentication.AuthenticationManager authenticationManager) {
        super.setAuthenticationManager(authenticationManager);
        setFilterProcessesUrl("/api/auth/user-login");
        setUsernameParameter("username");
        setPasswordParameter("password");
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {

        logger.info("[AUTH] JSON LOGIN HIT: {}", request.getRequestURI());

        String username;
        String password;

        if (isJson(request)) {
            try {
                Map<String, Object> body = mapper.readValue(
                        request.getInputStream(),
                        new TypeReference<Map<String, Object>>() {}
                );

                username = body.get(getUsernameParameter()) == null ? "" : String.valueOf(body.get(getUsernameParameter()));
                password = body.get(getPasswordParameter()) == null ? "" : String.valueOf(body.get(getPasswordParameter()));

            } catch (IOException e) {
                // IMPORTANT: Do NOT throw RuntimeException -> avoids 500 + HTML error page
                logger.warn("[AUTH] Invalid JSON payload for login");
                throw new AuthenticationServiceException("INVALID_LOGIN_PAYLOAD", e);
            }
        } else {
            username = obtainUsername(request);
            password = obtainPassword(request);
            if (username == null) username = "";
            if (password == null) password = "";
        }

        username = username.trim();

        if (username.isEmpty() || password.isEmpty()) {
            // Keep message generic (no echo of user input)
            throw new BadCredentialsException("Invalid username or password");
        }

        UsernamePasswordAuthenticationToken authRequest =
                new UsernamePasswordAuthenticationToken(username, password);

        setDetails(request, authRequest);
        logger.info("[AUTH] Authenticating user");
        return this.getAuthenticationManager().authenticate(authRequest);
    }

    private boolean isJson(HttpServletRequest request) {
        String ct = request.getContentType();
        return ct != null && ct.toLowerCase().contains("application/json");
    }
}
