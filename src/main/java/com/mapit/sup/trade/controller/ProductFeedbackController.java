package com.mapit.sup.trade.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.entity.Users;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.trade.dto.FeedbackRequestDTO;
import com.mapit.sup.trade.entity.ProductFeedback;
import com.mapit.sup.trade.repository.ProductFeedbackRepository;
import com.mapit.sup.trade.service.FeedbackService;
import com.mapit.sup.util.SUPUtil;

@RestController
@RequestMapping("/feedback")
public class ProductFeedbackController {

	@Autowired
	private FeedbackService feedbackService;

	@Autowired
	ProductFeedbackRepository feedbackRepository;

	@Autowired
	private UserRepository userRepository;
	
	@Value("${feedback.images.upload-dir}")
	private String feedbackBaseUrl;

	private User user;

	@PostMapping("/submitFeedback")
	public ResponseEntity<FeedbackRequestDTO> submitFeedback(

			@ModelAttribute FeedbackRequestDTO dto) {
		System.out.println("feedback api called");

		user = SUPUtil.getUserDetail();
		String username = user.getUsername();
		Long userId1 = null;

		if (user != null && username != null) {
			Users user1 = userRepository.findByUsername(username);
			if (user1 != null)
				userId1 = user1.getId();
		}

		try {
			Long feedbackId = feedbackService.submitFeedback(userId1, dto);

//			FeedbackRequestDTO response = new FeedbackRequestDTO();
//
//			response.setId(feedbackId);
//			response.setUserId(userId1);
//			response.setCreatedAt(java.time.LocalDateTime.now());
//			response.setRating(dto.getRating());
//			response.setDescription(dto.getDescription());
			Optional<ProductFeedback> o = feedbackRepository.findById(feedbackId);

			FeedbackRequestDTO response = new FeedbackRequestDTO();

			if(o.isPresent()) {
				ProductFeedback saved = o.get();
				response.setId(saved.getId());
				response.setUserId(userId1);
				response.setCreatedAt(saved.getCreatedAt());
				response.setRating(saved.getRating());
				response.setDescription(saved.getDescription());
				List<String> imageUrls = new ArrayList<>();

				if (saved.getImage_1() != null) {
				    imageUrls.add("feedback-images/"+ saved.getImage_1());
				}
				if (saved.getImage_2() != null) {
				    imageUrls.add("feedback-images/" + saved.getImage_2());
				}
				response.setImages1(imageUrls);
			}
			

			return ResponseEntity.ok(response);

		} catch (IllegalArgumentException e) {
			FeedbackRequestDTO error = new FeedbackRequestDTO();
			error.setDescription(e.getMessage());
			return ResponseEntity.badRequest().body(error);

		} catch (Exception e) {
			e.printStackTrace();
			FeedbackRequestDTO error = new FeedbackRequestDTO();
			error.setDescription("Server error");
			return ResponseEntity.status(500).body(error);
		}
	}

	@GetMapping("/order-item/{orderItemId}")
	public ResponseEntity<Map<String, Object>> getFeedback(@PathVariable Long orderItemId) {
	    user = SUPUtil.getUserDetail();
	    Long userId1 = null;

	    if (user != null && user.getUsername() != null) {
	        Users user1 = userRepository.findByUsername(user.getUsername());
	        if (user1 != null) {
	            userId1 = user1.getId();
	        }
	    }

	    FeedbackRequestDTO feedbackDto = feedbackService.getFeedback(userId1, orderItemId);

	    Map<String, Object> response = new LinkedHashMap<>();
	    response.put("status", true);

	    if (feedbackDto != null) {
	        response.put("message", "Feedback fetched successfully");
	        response.put("data", feedbackDto);
	    } else {
	        response.put("message", "No feedback submitted yet for this order item");
	        response.put("data", null); 
	    }

	    return ResponseEntity.ok(response);
	}

	@GetMapping("/product/review/{productMasterId}")
	public Map<String, Object> getProductReviews(@PathVariable Long productMasterId) {

		return feedbackService.getReviewsWithSummary(productMasterId);
	}

}
