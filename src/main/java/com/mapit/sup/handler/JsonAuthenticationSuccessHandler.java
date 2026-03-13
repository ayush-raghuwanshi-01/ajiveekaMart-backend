package com.mapit.sup.handler;

import java.io.IOException;
import java.util.Date;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mapit.sup.authToken.TokenService;
import com.mapit.sup.dto.LoginResponse;
import com.mapit.sup.entity.Users;
import com.mapit.sup.service.UserService;

@Component
public class JsonAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(JsonAuthenticationSuccessHandler.class);
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserService userService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req,
                                        HttpServletResponse res,
                                        Authentication auth) throws IOException {

        // Fetch user (safe)
        Users u = null;
        try {
            u = userService.findByUserName(auth.getName());
        } catch (Exception e) {
            logger.warn("[AUTH] User fetch failed after login success for username='{}'", auth.getName());
        }

        // Build UserDetails (token service compatibility)
        org.springframework.security.core.userdetails.UserDetails userDetails =
                new org.springframework.security.core.userdetails.User(
                        auth.getName(),
                        "",
                        auth.getAuthorities()
                );

        UsernamePasswordAuthenticationToken securityAuth =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(securityAuth);

        String roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                //.collect(Collectors.joining(","));
                .filter(authority -> authority.startsWith("ROLE_"))
                .collect(Collectors.joining(","));
                

        // Create token
        String token = tokenService.createToken(securityAuth);

        // Response
        res.setStatus(HttpServletResponse.SC_OK);
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");

        // Optional: choose ONE place for token.
        // If frontend reads body token, header is optional. If header used, ensure CORS exposed header present.
        res.setHeader("Authorization", "Bearer " + token);

        Long userId = (u != null ? u.getId() : null);
        String demography = (u != null ? u.getDistrict() : null);

        boolean forceChange = shouldForcePasswordChange(u);

        LoginResponse body = new LoginResponse();
        body.setUsername(auth.getName());
        body.setUserId(userId);
        body.setRole(roles);
        logger.info("role is : {}",roles);
        // If you want to avoid sending token in body, comment this next line:
        body.setToken(token);

        body.setMessage("Login Successful");
        body.setStatus("SUCCESS");
        body.setDemography(demography);

        // ✅ Put forceChange into response (add setter/field if not present)
        // body.setForcePasswordChange(forceChange);

        mapper.writeValue(res.getWriter(), body);

        logger.info("[AUTH] LOGIN SUCCESS username='{}' roles='{}' forceChange={}", auth.getName(), roles, forceChange);
    }

    private boolean shouldForcePasswordChange(Users u) {
        if (u == null) return false; // or true, if you want strict behaviour

        boolean forceChange = false;

        Date lastChanged = u.getPasswordLastChanged();
        if (lastChanged == null) {
            forceChange = true;
        } else {
            long diffMillis = new Date().getTime() - lastChanged.getTime();
            long diffDays = diffMillis / (1000L * 60 * 60 * 24);
            if (diffDays >= 30) {
                forceChange = true;
            }
        }

        if ("Y".equalsIgnoreCase(u.getForcePasswordChange())) {
            forceChange = true;
        }

        return forceChange;
    }
}
