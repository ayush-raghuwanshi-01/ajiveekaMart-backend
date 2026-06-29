package com.mapit.sup.controller;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.dto.ChangePasswordRequest;
import com.mapit.sup.service.UserService;

@RestController
@RequestMapping("/api/user")
public class ChangePasswordController {

	@Autowired
	private UserService userService;
	
	@PostMapping("/changepassword")
	public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {

		System.out.println("******************");
		boolean success = userService.changePassword(Long.valueOf(request.getUserId()), request.getOldPassword(),
				request.getNewPassword());

		if (!success) {
			return ResponseEntity.badRequest().body(Collections.singletonMap("message", "Old password incorrect"));
		}

		return ResponseEntity.ok(Collections.singletonMap("message", "Password updated successfully"));
	}
}
