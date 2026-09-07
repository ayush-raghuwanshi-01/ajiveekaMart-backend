package com.mapit.sup.trade.controller;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

import com.mapit.sup.constants.Constants;
import com.mapit.sup.entity.Users;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.trade.dto.CustomerReturnItemBankDetailsDTO;
import com.mapit.sup.trade.dto.CustomerReturnItemBankDetailsRequestDTO;
import com.mapit.sup.trade.entity.Customer;
import com.mapit.sup.trade.repository.CustomerRepository;
import com.mapit.sup.trade.service.CustomerReturnItemBankDetailsService;
import com.mapit.sup.trade.serviceimpl.CustomerServiceImpl;
import com.mapit.sup.util.SUPUtil;


@RestController
@RequestMapping("/customer")
public class CustomerReturnItemBankDetailsController {
	
	@Autowired
	private CustomerRepository customerRepository;
	
	@Autowired
	private UserRepository userRepository;

    @Autowired
    private CustomerReturnItemBankDetailsService customerReturnItemBankDetailsService;


    @PostMapping("/saveCustomerBankDetails")
    public ResponseEntity<?> saveCustomerBankDetails(
            @RequestBody CustomerReturnItemBankDetailsRequestDTO request) {

        try {

            // Get logged-in user
//            User user = SUPUtil.getUserDetail();
//
//            if (user == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body("User is not logged in");
//            }
//
//            // Get user id and customer id from logged-in user
//            Long userId = user.getId();
//            Long customerId = user.getCustomerId();
        	
        	User user = SUPUtil.getUserDetail();

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User is not logged in");
            }

            String userName = user.getUsername();
            Users users = userRepository.findByUsernameAndStatus(userName, Constants.STATUS_ACTIVE);
            Customer customer =  customerRepository.findByUsers_Id(users.getId());
            

            // Get application user details using username
//            YourUserDetails userDetails =
//                    userService.getUserDetailsByUsername(username);
//
//            if (userDetails == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body("User details not found");
//            }
//
            Long userId = users.getId();
            Long customerId = customer.getId();
            
//            Long userId = 100L;
//            Long customerId = 100L;


            // Save bank details
            CustomerReturnItemBankDetailsDTO response =
                    customerReturnItemBankDetailsService.saveBankDetails(
                            request,
                            userId,
                            customerId
                    );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }
    
    @GetMapping("/getCustomerBankDetails")
    public ResponseEntity<?> getCustomerBankDetails() {

        try {

            User user = SUPUtil.getUserDetail();

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User is not logged in");
            }

           
            String userName = user.getUsername();
            Users users = userRepository.findByUsernameAndStatus(userName, Constants.STATUS_ACTIVE);
            Customer customer =  customerRepository.findByUsers_Id(users.getId());
            Long customerId = customer.getId();

//            YourUserDetails userDetails =
//                    userService.getUserDetailsByUsername(username);
//
//            if (userDetails == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body("User details not found");
//            }

//            Long customerId = userDetails.getCustomerId();
//            Long customerId = customer.getId();

            List<CustomerReturnItemBankDetailsDTO> response =
                    customerReturnItemBankDetailsService
                            .getBankDetails(customerId);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }
    
    
    @PutMapping("/setDefaultCustomerBankDetails/{id}")
    public ResponseEntity<?> setDefaultCustomerBankDetails(
            @PathVariable Long id) {

        try {

            User user = SUPUtil.getUserDetail();

            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User is not logged in");
            }

            String username = user.getUsername();
            String userName = user.getUsername();
            Users users = userRepository.findByUsernameAndStatus(userName, Constants.STATUS_ACTIVE);
            Customer customer =  customerRepository.findByUsers_Id(users.getId());
            Long customerId = customer.getId();

//            YourUserDetails userDetails =
//                    userService.getUserDetailsByUsername(username);
//
//            if (userDetails == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body("User details not found");
//            }
//
//            Long customerId = userDetails.getCustomerId();

            customerReturnItemBankDetailsService
                    .setDefaultBankDetails(id, customerId);

            return ResponseEntity.ok(
                    "Bank account set as default successfully");

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }
}