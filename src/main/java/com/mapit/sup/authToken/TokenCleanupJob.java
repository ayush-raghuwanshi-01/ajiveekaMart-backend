package com.mapit.sup.authToken;

import java.time.LocalDateTime;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/**
 * 
 * @author Manoj Sethiya
 */
@Component
@RequiredArgsConstructor
public class TokenCleanupJob {

	private final AuthTokenRepository tokenRepository;

	// Runs every night at 2 AM
	@Scheduled(cron = "0 0 2 * * ?")
	@Transactional
	public void cleanupExpiredTokens() {
		System.out.println("[TOKEN CLEANUP] Running at " + LocalDateTime.now());
		tokenRepository.deleteByExpiryTimeBefore(LocalDateTime.now());
		tokenRepository.deleteByActiveFalse();
	}
}
