package com.mapit.sup.trade.serviceimpl;


import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mapit.sup.entity.Users;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.trade.exception.UnipayIntegrationException;
import com.mapit.sup.trade.service.UnipayUserKeyResolverService;
import com.mapit.sup.util.SUPUtil;

@Service
public class UnipayUserKeyResolverServiceImpl implements UnipayUserKeyResolverService {

	private final UserRepository userRepository;

	public UnipayUserKeyResolverServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public String resolveCurrentPortalUsername() {
		org.springframework.security.core.userdetails.User springUser = SUPUtil.getUserDetail();
		if (springUser != null && springUser.getUsername() != null && !springUser.getUsername().trim().isEmpty()) {
			return springUser.getUsername().trim();
		}

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getName() != null && !authentication.getName().trim().isEmpty()) {
			return authentication.getName().trim();
		}

		throw new UnipayIntegrationException("Unable to resolve current logged-in portal user");
	}

	@Override
	public String resolveAuditUsername(String providedUsername) {
		if (providedUsername != null) {
			String value = providedUsername.trim();
			if (!value.isEmpty() && !"SYSTEM".equalsIgnoreCase(value)) {
				return value;
			}
		}
		return resolveCurrentPortalUsername();
	}

	@Override
	public String resolvePushUserKey(String providedUsername) {
		String username = resolveAuditUsername(providedUsername);
		Users user = userRepository.findActiveByUsername(username);

		if (user == null) {
			throw new UnipayIntegrationException("Portal user not found or inactive: " + username);
		}
		if (isBlank(user.getUnipayUserKey())) {
			throw new UnipayIntegrationException("UniPay user key is not mapped for portal user: " + username);
		}
		return user.getUnipayUserKey().trim();
	}

	@Override
	public String resolveSignatoryUserKey(String providedUsername) {
		String username = resolveAuditUsername(providedUsername);
		Users user = userRepository.findActiveByUsername(username);

		if (user == null) {
			throw new UnipayIntegrationException("Portal user not found or inactive: " + username);
		}

		if (!isBlank(user.getUnipaySignatoryUserKey())) {
			return user.getUnipaySignatoryUserKey().trim();
		}

		if (!isBlank(user.getUnipayUserKey())) {
			return user.getUnipayUserKey().trim();
		}

		throw new UnipayIntegrationException("Neither UniPay signatory key nor UniPay user key is mapped for portal user: " + username);
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
