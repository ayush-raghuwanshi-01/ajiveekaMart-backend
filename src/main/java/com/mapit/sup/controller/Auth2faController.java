package com.mapit.sup.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.authToken.AuthTokenEntity;
import com.mapit.sup.authToken.AuthTokenRepository;
import com.mapit.sup.authToken.TokenService;
import com.mapit.sup.dto.LoginSessionData;
import com.mapit.sup.entity.Users;
import com.mapit.sup.service.Login2faService;
import com.mapit.sup.service.UserService;
import com.mapit.sup.trade.dto.ApiResponse;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class Auth2faController {

	private static final Logger logger = LoggerFactory.getLogger(Auth2faController.class);

	@Autowired
	private Login2faService login2faService;

	@Autowired
	private UserService userService;

	@Autowired
	private TokenService tokenService;

	@Autowired
	@Qualifier("securityUserDetailsService")
	private UserDetailsService securityUserDetailsService;
	
	@Autowired
	private AuthTokenRepository tokenRepository;

	@PostMapping("/verify-2fa")
	public ResponseEntity<ApiResponse<LoginSessionData>> verify2fa(@RequestBody Map<String, String> body,
			HttpServletResponse response) {

		String username = body != null && body.get("username")!= null ? body.get("username") : null;
		String otp = body != null && body.get("otp")!= null ? body.get("otp") : null;

		try {
			String verifiedUsername = login2faService.verifyOtp(username, otp);
			Users u = userService.findByUserName(verifiedUsername);
			if (u == null) {
				return ResponseEntity.badRequest()
						.body(new ApiResponse<>(false, "User not found", null));
			}

			UserDetails userDetails = securityUserDetailsService.loadUserByUsername(verifiedUsername);
			UsernamePasswordAuthenticationToken securityAuth =
					new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

			String token = tokenService.createToken(securityAuth);
			response.setHeader("Authorization", "Bearer " + token);
			
			AuthTokenEntity tokenEntity = tokenRepository.findByTokenAndActive(token, true);
			LocalDateTime expiryTime = tokenEntity != null ? tokenEntity.getExpiryTime() : null;
			String roles = userDetails.getAuthorities().stream()
					.map(GrantedAuthority::getAuthority)
					.filter(a -> a.startsWith("ROLE_"))
					.collect(Collectors.joining(","));
			

			LoginSessionData data = new LoginSessionData();
			data.setLoginStep("SUCCESS");
			data.setUsername(verifiedUsername);
			data.setUserId(u.getId());
			data.setRole(roles);
			data.setToken(token);
			data.setDemography(u.getDistrict());
			
			DateTimeFormatter formatter =
			        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

			data.setExpiryTime(expiryTime != null? expiryTime.format(formatter): null);
			

			logger.info("[2FA] verify success username='{}' roles='{}'", verifiedUsername, roles);
			return ResponseEntity.ok(new ApiResponse<>(true, "Login Successful", data));

		} catch (IllegalArgumentException | IllegalStateException e) {
			String code = e.getMessage();
			logger.warn("[2FA] verify failed: {}", code);
			return ResponseEntity.badRequest()
					.body(new ApiResponse<>(false, mapErrorMessage(code), null));
		} catch (Exception e) {
			logger.error("[2FA] verify error", e);
			return ResponseEntity.internalServerError()
					.body(new ApiResponse<>(false, "Unable to verify OTP. Please try again.", null));
		}
	}

	@PostMapping("/resend-2fa")
	public ResponseEntity<ApiResponse<LoginSessionData>> resend2fa(@RequestBody Map<String, String> body) {
		String username = body != null ? body.get("username") : null;

		try {
			String verifiedUsername = login2faService.resendOtp(username);
			LoginSessionData data = new LoginSessionData();
			data.setLoginStep("OTP_RESENT");
			data.setUsername(verifiedUsername);
			String apiOtp = login2faService.getOtpForApiResponse();
			if (StringUtils.isNotBlank(apiOtp)) {
				data.setOtp(apiOtp);
			}
			return ResponseEntity.ok(new ApiResponse<>(true, "OTP resent successfully", data));
		} catch (IllegalArgumentException | IllegalStateException e) {
			String code = e.getMessage();
			return ResponseEntity.badRequest()
					.body(new ApiResponse<>(false, mapErrorMessage(code), null));
		} catch (Exception e) {
			logger.error("[2FA] resend error", e);
			return ResponseEntity.internalServerError()
					.body(new ApiResponse<>(false, "Unable to resend OTP. Please try again.", null));
		}
	}

	private String mapErrorMessage(String code) {
		if (StringUtils.isBlank(code)) {
			return "OTP verification failed";
		}
		switch (code) {
		case "INVALID_OTP":
			return "Invalid OTP. Please try again.";
		case "OTP_EXPIRED":
			return "OTP has expired. Please resend OTP.";
		case "TOO_MANY_ATTEMPTS":
			return "Too many invalid attempts. Please resend OTP.";
		case "OTP_ALREADY_USED":
			return "OTP already used. Please login again.";
		case "INVALID_USERNAME":
			return "Invalid or expired login session. Please login again.";
		case "RESEND_COOLDOWN":
			return "Please wait before requesting another OTP.";
		default:
			return code;
		}
	}
}
