package com.mapit.sup.service.impl;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mapit.sup.bean.ChangePasswordBean;
import com.mapit.sup.bean.UserBean;
import com.mapit.sup.constants.Constants;
import com.mapit.sup.entity.Role;
import com.mapit.sup.entity.Users;
import com.mapit.sup.exception.SUPBusinessException;
import com.mapit.sup.repository.RoleRepository;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.service.NotificationService;
import com.mapit.sup.service.UserService;
import com.mapit.sup.trade.dto.DistrictActiveUserStats;
import com.mapit.sup.trade.entity.UserPasswordHistory;
import com.mapit.sup.trade.enums.WhatsappEvent;
import com.mapit.sup.trade.repository.UserPasswordHistoryRepository;
import com.mapit.sup.trade.service.SendWhatsappMessageNotifications;
import com.mapit.sup.trade.service.UserPasswordHistoryService;
import com.mapit.sup.util.SHAHashingUtil;

@Service
public class UserServiceImpl implements UserService {

	public static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private RoleRepository roleRepository;
	
	@Autowired
	NotificationService notificationService;
	
	@Autowired 
	private PasswordEncoder passwordEncoder;

	@Autowired
    private UserPasswordHistoryRepository passwordHistoryRepository;
	
	@Autowired
	private UserPasswordHistoryService userPasswordHistoryService;
	
	@Autowired
	private SendWhatsappMessageNotifications sendWhatsappMessageNotifications;
	
	
	@Override
	public Users findByUserName(String userName) {
		return userRepository.findByUsernameAndStatus(userName, Constants.STATUS_ACTIVE);
	}

	@Override
	public Users findByEmailId(String emailId) {
		return userRepository.findByEmailId(emailId);
	}

	@Override
	public Users findByEmailIdAndStatus(String emailId, String status) {
		return userRepository.findByEmailIdAndStatus(emailId, status);
	}

	@Override
	public void changePassword(ChangePasswordBean changePassword, String userName) throws SUPBusinessException {

		try {
			Users userEntity = userRepository.findByUsernameAndStatus(userName, Constants.STATUS_ACTIVE);

			if (userEntity != null) {
				userEntity.setPassword(changePassword.getPassword());
				userEntity.setVerificationRandomString(changePassword.getPasswordStr());
				userRepository.save(userEntity);
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
		}
	}
/*
	@Override
	public void resetPassword(String emailId) throws SUPBusinessException {
		logger.info("resetPassword method");
		try {
			List<Users> userEntites = userRepository.findByMobileNoAndStatus(emailId, Constants.STATUS_ACTIVE);
			logger.info("userEntites " + userEntites.size());
			if (userEntites != null && !userEntites.isEmpty()) {
				Users userEntity = userEntites.get(0);
				 String password = SUPUtil.generatePassword();
				PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

				String encodedPassword = passwordEncoder.encode(SHAHashingUtil.encryptPassword(password));
				userEntity.setPassword(encodedPassword);
				userEntity.setVerificationRandomString(password);

				userRepository.save(userEntity);

			notificationService.sendPasswordResetNotification(userEntity.getEmailId(), userEntity.getMobileNo(), password, userEntity.getUsername());
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
		}
	}
	*/
	//**************resetotp as password****************************************
	@Override
	public void resetPassword(String emailId,String otp) throws SUPBusinessException {
		logger.info("resetPassword method");
		try {
			List<Users> userEntites = userRepository.findByMobileNoAndStatus(emailId, Constants.STATUS_ACTIVE);
			logger.info("userEntites " + userEntites.size());
			if (userEntites != null && !userEntites.isEmpty()) {
				Users userEntity = userEntites.get(0);
				 //String password = SUPUtil.generatePassword();
				String password = otp;
				PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

				String encodedPassword = passwordEncoder.encode(SHAHashingUtil.encryptPassword(password));
				userEntity.setPassword(encodedPassword);
				userEntity.setVerificationRandomString(password);

				userRepository.save(userEntity);

			notificationService.sendPasswordResetNotification(userEntity.getEmailId(), userEntity.getMobileNo(), password, userEntity.getUsername());
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
		}
	}
	//**************************************************************************

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String registerNewAccount(UserBean userBean, String verifyServiceUrl) throws SUPBusinessException {

		try {
			Users user = userRepository.findByEmailIdAndStatusNot(userBean.getEmailId(), Constants.STATUS_DELETED);
			if (user != null) {
				return "User with given Email Already exist!";
			} else {
				user = new Users();
				convertUserBeanToEntity(user, userBean);

				String verificationRandomString = SHAHashingUtil.encryptPassword(SHAHashingUtil.generatePassword())
						.toString();

				user.setVerificationRandomString(verificationRandomString);

				userRepository.save(user);
				Set<Role> roles = new HashSet<>();
				user.setRoles(roles);
				return null;
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
			throw new SUPBusinessException(e.getMessage());
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public String registerExistingAccount(UserBean userBean, String verifyServiceUrl) throws SUPBusinessException {

		try {
			Users user = userRepository.findByEmailIdAndStatusNot(userBean.getEmailId(), Constants.STATUS_DELETED);

			Users userAlreadyExists = userRepository.findByUsernameAndStatusNot(userBean.getEmailId(),
					Constants.STATUS_DELETED);

			if (user != null) {
				return "User with given Email Already exist!";
			} else if (userAlreadyExists != null) {
				return "Entrepreneur with Account No. " + userBean.getEmailId() + " already registered!";
			} else {
				user = new Users();
				convertUserBeanToEntity(user, userBean);

				String verificationRandomString = SHAHashingUtil.encryptPassword(SHAHashingUtil.generatePassword())
						.toString();

				// user.setVerificationRandomString(verificationRandomString);

				userRepository.save(user);

				String emailLink = verifyServiceUrl + "?id=" + user.getId() + "&verificationStr="
						+ verificationRandomString;

				// sending email for verification
//				notificationService.sendRegistrationNotification(
//						user.getEmailId(), user.getMobileNo(), emailLink);
				return null;
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
			throw new SUPBusinessException(e.getMessage());
			// return DMFConstants.ERROR_SAVING_DATA;
		}
	}

	private Users convertUserBeanToEntity(Users entity, UserBean bean) throws SUPBusinessException {

		PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

		if (entity != null && bean != null) {
			entity.setUsername(bean.getUsername());
			if (!StringUtils.isEmpty(bean.getPassword())) {
				entity.setPassword(passwordEncoder.encode(bean.getPassword()));
			}
			// entity.setName(bean.getEntrepreneurName());
			entity.setEmailId(bean.getEmailId());
			entity.setMobileNo(bean.getMobileNo());
			entity.setName(bean.getName());

			entity.setStatus(Constants.STATUS_PENDING_VERIFICATION);

		}
		return entity;
	}

	@Override
	public String verifyEmail(Long id, String verificationStr) {

		try {

			Users user = userRepository.findByIdAndVerificationRandomString(id, verificationStr);
			if (user != null) {
				String status = user.getStatus();
				if (!status.equals(Constants.STATUS_PENDING_VERIFICATION)) {
					return "Already Verified";
				}
				user.setStatus(Constants.STATUS_PENDING_ACTIVATION);
				userRepository.save(user);
//				notificationService.sendEmailVerificationNotification(
//						user.getEmailId(), user.getMobileNo());

				return "Email Verified";
			}
			return null;
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
			return null;
		}
	}

	@Override
	public Users findByMobileNoAndStatus(String mobileNo, String status) {
		List<Users> users = userRepository.findByMobileNoAndStatus(mobileNo, status);
		if (null != users && !users.isEmpty()) {
			return users.get(0);
		} else
			return null;
	}

	@Override
	public Users findById(Long id) {
		Optional<Users> o =  userRepository.findById(id);
		if(o.isPresent()) {
			return o.get();
		}
		return null;
	}

	@Override
	public Users findByUserNameOrMobileNo(String userName, String mobileNo) {
		 
		List<Users>  users =  userRepository.findByUsernameOrMobileNo(userName,mobileNo);
		
		if(users!=null && users.size()>0)
			return users.get(0);
		else
		    return null;
	}

	
	@Override
	public Users addSeller(UserBean userBean) throws SUPBusinessException {
		Users user = new Users();
		try {
			//Users user = userRepository.findByEmailIdAndStatusNot(userBean.getEmailId(), Constants.STATUS_DELETED);
			//Users user = userRepository.findByUsernameAndStatusNot(userBean.getUsername(), Constants.STATUS_DELETED);
			
			if (userBean != null) {
				
				user = convertUserBeanToEntity(user, userBean);
				String verificationRandomString = SHAHashingUtil.encryptPassword(userBean.getPassword()).toString();
				user.setVerificationRandomString(verificationRandomString);
				Set<Role> roles = new HashSet<>();
				roles.add(roleRepository.findById(Constants.ROLE_CUSTOMER).get());
				user.setRoles(roles);
				user.setStatus(Constants.STATUS_ACTIVE);
				user= userRepository.save(user);
				//return user;
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
			//throw new SUPBusinessException(e.getMessage());
			throw new SUPBusinessException("There is some issue while processing your request, please try again later.");
		}
		return user;
	}

	@Override
	public Users addServiceProvider(UserBean userBean) throws SUPBusinessException {
		Users user = new Users();
		try {
			//Users user = userRepository.findByEmailIdAndStatusNot(userBean.getEmailId(), Constants.STATUS_DELETED);
			//Users user = userRepository.findByUsernameAndStatusNot(userBean.getUsername(), Constants.STATUS_DELETED);

			if (userBean != null) {

				user = convertUserBeanToEntity(user, userBean);
				String verificationRandomString = SHAHashingUtil.encryptPassword(userBean.getPassword()).toString();
				user.setVerificationRandomString(verificationRandomString);
				Set<Role> roles = new HashSet<>();
				roles.add(roleRepository.findById(Constants.ROLE_SERVICE_PROVIDER).get());
				user.setRoles(roles);
				user.setStatus(Constants.STATUS_ACTIVE);
				user= userRepository.save(user);
				//return user;
			}
		} catch (Exception e) {
			logger.error("An exception occurred.", e);
			//throw new SUPBusinessException(e.getMessage());
			throw new SUPBusinessException("There is some issue while processing your request, please try again later.");
		}
		return user;
	}


	
	//*********************rakesh*********************************
	@Override
	public Long countTotalActiveUsers() {
		final String ACTIVE_STATUS = "Active";
		Long count = userRepository.countByStatus(ACTIVE_STATUS);

		return (count != null) ? count : 0L;
	}
	
	@Override
	public List<DistrictActiveUserStats> getDistrictContributionStats() {
		List<Object[]> rawResults = userRepository.findDistrictContributionRawData();

		List<DistrictActiveUserStats> result = rawResults.stream().map(row -> {
			String districtName = (String) row[0];

			Long districtActiveUsers = ((Number) row[1]).longValue();

			Long grandTotalActiveUsers = ((Number) row[2]).longValue();

			java.math.BigDecimal bigDecimalPercentage = (java.math.BigDecimal) row[3];
			Double contributionPercentage = bigDecimalPercentage.doubleValue();

			return new DistrictActiveUserStats(districtName, districtActiveUsers, grandTotalActiveUsers,
					contributionPercentage);
		}).collect(Collectors.toList());

		return result;
	}

	@Override
	public boolean changePassword(Long userId, String oldPwd, String newPwd) {
		try {
			Optional<Users> o = userRepository.findById(userId);
			   
		    if(o.isEmpty()) {
		    	throw new RuntimeException("User not found");
		    }

		    //removed old passsword validation
//		    if (!passwordEncoder.matches(oldPwd, user.getPassword())) {
//		        return false;
//		    }
		    Users user = o.get();
		    user.setPasswordLastChanged(new Date());
		    user.setForcePasswordChange("N");
		    
		    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
			String encodedPassword;
			encodedPassword = passwordEncoder.encode(SHAHashingUtil.encryptPassword(newPwd));
			user.setPassword(encodedPassword);
			userRepository.save(user);
			userPasswordHistoryService.savePassword(user.getId(), encodedPassword);
			   //*********success whatsapp msg************************
			 logger.info("sendWhatsappMessage CALLED | event={} | lang={} | mobile={} | vars={}",
					    WhatsappEvent.PASSWORD_CHANGE_SUCCESSFUL,
					    "en",
					    user.getMobileNo(),
					    Arrays.asList(user.getName())
					);
			 sendWhatsappMessageNotifications.sendWhatsappMessage(
					 
					 
				        WhatsappEvent.PASSWORD_CHANGE_SUCCESSFUL,
				        "en", //language code
				        user.getMobileNo(),
				        Arrays.asList(user.getName())
				);
	           //*************************************************************
			return true;
		} catch (SUPBusinessException e) {
			logger.error("Error changing password " , e);
			return false;
		}
	}

	private void checkPasswordReuse(Long userId, String shaPassword)
	        throws Exception {

	    List<UserPasswordHistory> lastPasswords =
	        passwordHistoryRepository.findTop5ByUserIdOrderByChangedAtDesc(userId);

	    for (UserPasswordHistory p : lastPasswords) {
	        if (passwordEncoder.matches(shaPassword, p.getPasswordHash())) {
	            throw new Exception(
	                "New password must not be same as last 5 passwords."
	            );
	        }
	    }
	}

	
}
