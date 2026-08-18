package com.mapit.sup.handler;

import java.io.IOException;
import java.util.Date;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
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
import com.mapit.sup.filter.JsonUsernamePasswordAuthenticationFilter;
import com.mapit.sup.service.Login2faService;
import com.mapit.sup.service.UserService;

@Component
public class JsonAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(JsonAuthenticationSuccessHandler.class);
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserService userService;

    @Autowired
    private Login2faService login2faService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest req,
                                        HttpServletResponse res,
                                        Authentication auth) throws IOException {

        Users u = null;
        try {
            u = userService.findByUserName(auth.getName());
        } catch (Exception e) {
            logger.warn("[AUTH] User fetch failed after login success for username='{}'", auth.getName());
        }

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
                .filter(authority -> authority.startsWith("ROLE_"))
                .collect(Collectors.joining(","));

        // --- Decide login type ---
        // Normal login: forgotPassword not, sent → apply 2FA (OTP after password)
        // Forgot Password screen: forgotPassword=true → skip 2FA (OTP already used as password)
        boolean isForgotPasswordLogin = Boolean.TRUE.equals(
                req.getAttribute(JsonUsernamePasswordAuthenticationFilter.ATTR_FORGOT_PASSWORD));

        res.setStatus(HttpServletResponse.SC_OK);
        res.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");

        Long userId = (u != null ? u.getId() : null);
        String demography = (u != null ? u.getDistrict() : null);
        boolean forceChange = shouldForcePasswordChange(u);


        if (!isForgotPasswordLogin) {
        // Normal login → send 2FA OTP, return PENDING_2FA (no session token yet)
            try {
                if (u == null || StringUtils.isBlank(u.getMobileNo())) {
                    LoginResponse fail = new LoginResponse();
                    fail.setUsername(auth.getName());
                    fail.setUserId(userId);
                    fail.setRole(roles);
                    fail.setStatus("FAIL");
                    fail.setMessage("Mobile number not registered. Cannot complete 2FA login.");
                    mapper.writeValue(res.getWriter(), fail);
                    logger.warn("[AUTH] 2FA blocked — no mobile for username='{}'", auth.getName());
                    return;
                }

                login2faService.createAndSendOtp(u);

                SecurityContextHolder.clearContext();

                LoginResponse pending = new LoginResponse();
                pending.setUsername(auth.getName());
                pending.setUserId(userId);
                pending.setRole(roles);
                pending.setDemography(demography);
                pending.setStatus("PENDING_2FA");
                pending.setMessage("OTP sent to registered mobile number. Please verify to complete login.");
                String apiOtp = login2faService.getOtpForApiResponse();
                if (StringUtils.isNotBlank(apiOtp)) {
                    pending.setOtp(apiOtp);
                }
                mapper.writeValue(res.getWriter(), pending);

                logger.info("[AUTH] LOGIN PENDING_2FA username='{}' roles='{}'", auth.getName(), roles);
                return;
            } catch (Exception e) {
                logger.error("[AUTH] Failed to start 2FA for username='{}'", auth.getName(), e);
                LoginResponse fail = new LoginResponse();
                fail.setUsername(auth.getName());
                fail.setUserId(userId);
                fail.setRole(roles);
                fail.setStatus("FAIL");
                fail.setMessage("Unable to send login OTP. Please try again.");
                mapper.writeValue(res.getWriter(), fail);
                return;
            }
        }

        // Forgot Password login → issue token directly (no second OTP)
        String token = tokenService.createToken(securityAuth);
        res.setHeader("Authorization", "Bearer " + token);

        LoginResponse body = new LoginResponse();
        body.setUsername(auth.getName());
        body.setUserId(userId);
        body.setRole(roles);
        logger.info("role is : {}", roles);
        body.setToken(token);
        body.setMessage("Login Successful");
        body.setStatus("SUCCESS");
        body.setDemography(demography);

        mapper.writeValue(res.getWriter(), body);

        logger.info("[AUTH] LOGIN SUCCESS username='{}' roles='{}' forceChange={} forgotPassword={}",
                auth.getName(), roles, forceChange, isForgotPasswordLogin);
    }

    private boolean shouldForcePasswordChange(Users u) {
        if (u == null) return false;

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
