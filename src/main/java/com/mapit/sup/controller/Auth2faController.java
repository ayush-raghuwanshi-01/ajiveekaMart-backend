package com.mapit.sup.controller;

import java.util.HashMap;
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

import com.mapit.sup.authToken.TokenService;
import com.mapit.sup.dto.LoginResponse;
import com.mapit.sup.entity.Users;
import com.mapit.sup.service.Login2faService;
import com.mapit.sup.service.UserService;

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

	@PostMapping("/verify-2fa")
	public ResponseEntity<LoginResponse> verify2fa(@RequestBody Map<String, String> body,
			HttpServletResponse response) {

		String username = body != null && body.get("username")!= null ? body.get("username") : null;
		String otp = body != null && body.get("otp")!= null ? body.get("otp") : null;

		LoginResponse resp = new LoginResponse();

		try {
			String verifiedUsername = login2faService.verifyOtp(username, otp);
			Users u = userService.findByUserName(verifiedUsername);
			if (u == null) {
				resp.setStatus("FAIL");
				resp.setMessage("User not found");
				return ResponseEntity.badRequest().body(resp);
			}

			UserDetails userDetails = securityUserDetailsService.loadUserByUsername(verifiedUsername);
			UsernamePasswordAuthenticationToken securityAuth =
					new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

			String token = tokenService.createToken(securityAuth);
			response.setHeader("Authorization", "Bearer " + token);

			String roles = userDetails.getAuthorities().stream()
					.map(GrantedAuthority::getAuthority)
					.filter(a -> a.startsWith("ROLE_"))
					.collect(Collectors.joining(","));

			resp.setUsername(verifiedUsername);
			resp.setUserId(u.getId());
			resp.setRole(roles);
			resp.setToken(token);
			resp.setDemography(u.getDistrict());
			resp.setStatus("SUCCESS");
			resp.setMessage("Login Successful");

			logger.info("[2FA] verify success username='{}' roles='{}'", verifiedUsername, roles);
			return ResponseEntity.ok(resp);

		} catch (IllegalArgumentException | IllegalStateException e) {
			String code = e.getMessage();
			resp.setStatus("FAIL");
			resp.setMessageCode(code);
			resp.setMessage(mapErrorMessage(code));
			logger.warn("[2FA] verify failed: {}", code);
			return ResponseEntity.badRequest().body(resp);
		} catch (Exception e) {
			logger.error("[2FA] verify error", e);
			resp.setStatus("FAIL");
			resp.setMessage("Unable to verify OTP. Please try again.");
			return ResponseEntity.internalServerError().body(resp);
		}
	}

	@PostMapping("/resend-2fa")
	public ResponseEntity<Map<String, Object>> resend2fa(@RequestBody Map<String, String> body) {
		Map<String, Object> resp = new HashMap<>();
		String username = body != null ? body.get("username") : null;

		try {
			String verifiedUsername = login2faService.resendOtp(username);
			resp.put("status", "SUCCESS");
			resp.put("message", "OTP resent successfully");
			resp.put("username", verifiedUsername);
			String apiOtp = login2faService.getOtpForApiResponse();
			if (StringUtils.isNotBlank(apiOtp)) {
				resp.put("otp", apiOtp);
			}
			return ResponseEntity.ok(resp);
		} catch (IllegalArgumentException | IllegalStateException e) {
			String code = e.getMessage();
			resp.put("status", "FAIL");
			resp.put("messageCode", code);
			resp.put("message", mapErrorMessage(code));
			return ResponseEntity.badRequest().body(resp);
		} catch (Exception e) {
			logger.error("[2FA] resend error", e);
			resp.put("status", "FAIL");
			resp.put("message", "Unable to resend OTP. Please try again.");
			return ResponseEntity.internalServerError().body(resp);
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
