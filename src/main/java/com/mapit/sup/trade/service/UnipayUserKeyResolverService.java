package com.mapit.sup.trade.service;

public interface UnipayUserKeyResolverService {

	String resolveCurrentPortalUsername();

	String resolveAuditUsername(String providedUsername);

	String resolvePushUserKey(String providedUsername);

	String resolveSignatoryUserKey(String providedUsername);
}
