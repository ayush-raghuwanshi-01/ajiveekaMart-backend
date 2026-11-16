// REPLACE ENTIRE FILE

package com.mapit.sup.controller;

import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.authToken.TokenService;
import com.mapit.sup.dto.LoginResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Autowired
	private TokenService tokenService;

	@GetMapping("/me")
    public LoginResponse me(Authentication auth) {
        LoginResponse response = new LoginResponse();

        if (auth == null) {
            response.setMessageCode("NOT_AUTHENTICATED");
            response.setStatus("FAIL");
            return response;
        }

        String roles = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.joining(","));

        // TODO: principal se actual userId/demography set karo
        response.setUsername(auth.getName());
        response.setUserId(null);
        response.setRole(roles);
        response.setMessageCode("SESSION_VALID");
        response.setStatus("SUCCESS");
        response.setDemography(null);

        return response;
    }

//    @PostMapping("/logout")
//    public LoginResponse logout(HttpServletRequest request) {
//        HttpSession session = request.getSession(false);
//        if (session != null) session.invalidate();
//
//        LoginResponse response = new LoginResponse();
//        response.setMessageCode("LOGOUT_SUCCESS");
//        response.setStatus("SUCCESS");
//        return response;
//    }
    
	@PostMapping("/logout")
	public ResponseEntity<String> logout(HttpServletRequest request) {

	    String header = request.getHeader("Authorization");

	    if (header != null && header.startsWith("Bearer ")) {
	        tokenService.invalidateToken(header.substring(7));
	    }
      HttpSession session = request.getSession(false);
      if (session != null) session.invalidate();
	    return ResponseEntity.ok("LOGOUT_SUCCESS");
	}


}
