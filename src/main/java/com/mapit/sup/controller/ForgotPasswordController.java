package com.mapit.sup.controller;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.mapit.sup.bean.ForgotPasswordBean;
import com.mapit.sup.exception.SUPBusinessException;
import com.mapit.sup.service.UserService;
import com.mapit.sup.validator.ForgotPasswordValidator;

@Controller
@RequestMapping(value = { "/setpassword/*"})
public class ForgotPasswordController {

	public static final Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);

	@Autowired
	ForgotPasswordValidator forgotPasswordValidator;
	
	@Autowired
	UserService userService;

	@PostMapping("/resetpassword")
	public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody ForgotPasswordBean forgotPasswordBean,
			BindingResult bindingResult, HttpServletRequest request) throws SUPBusinessException {

		logger.info("Resetting password for mobile: {}", forgotPasswordBean.getMobileNumber());

		String captchaText = forgotPasswordBean.getCaptchaText();
		logger.info("captchaText: " + captchaText);
		
		String otp = forgotPasswordBean.getOtp();
		logger.info("otp is {}", otp);
		
		
		
//		HttpSession session = request.getSession(false);
//		String captcha = request.getParameter("captchaText");//(session != null) ? (String) session.getAttribute(Constants.CAPTCHA_RESET) : null;

		Map<String, Object> response = new HashMap<>();

		if(otp==null) {
			response.put("message", "otp is null.");
			return ResponseEntity.ok(response);
		}

//		if (captcha == null || !captcha.equalsIgnoreCase(captchaText)) {
//			response.put("status", "FAIL");
//			response.put("message", "Wrong Captcha Text!");
//			return ResponseEntity.badRequest().body(response);
//		}

		// 🔹 Validate mobile number, send OTP, etc.
		forgotPasswordValidator.validate(forgotPasswordBean, bindingResult);
		
		if (bindingResult.hasErrors() == true) {
			response.put("status", false);//"FAIL");
			response.put("message", "Invalid mobile number or input data.");
			return ResponseEntity.badRequest().body(response);
		}

	    //userService.resetPassword(forgotPasswordBean.getMobileNumber(),otp);
		userService.resetPassword(
			    forgotPasswordBean.getUserId(),
			    forgotPasswordBean.getMobileNumber(),
			    otp
			);
		response.put("status", true);// "SUCCESS");
//		response.put("message", "OTP sent successfully to your mobile number!");
		response.put("message", "Your password has been reset successfully as OTP!");
		return ResponseEntity.ok(response);
	}

}
