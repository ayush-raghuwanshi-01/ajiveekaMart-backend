package com.mapit.sup.trade.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.trade.dto.UnipayTokenResult;
import com.mapit.sup.trade.service.UnipayAuthService;
import com.mapit.sup.trade.service.UnipayUserKeyResolverService;

@RestController
@RequestMapping("/api/unipay/disbursement")
public class UnipayDisbursementController {

    private final UnipayAuthService unipayAuthService;
    private final UnipayUserKeyResolverService unipayUserKeyResolverService;

    public UnipayDisbursementController(
            UnipayAuthService unipayAuthService,
            UnipayUserKeyResolverService unipayUserKeyResolverService) {
        this.unipayAuthService = unipayAuthService;
        this.unipayUserKeyResolverService = unipayUserKeyResolverService;
    }

    @GetMapping("/auth-token")
    public ResponseEntity<UnipayTokenResult> getAuthToken(
            @RequestParam(value = "type", required = false, defaultValue = "push") String type) {

        String userKey = resolveUserKeyByType(type);
        return ResponseEntity.ok(unipayAuthService.getTokenDetails(userKey));
    }

    @GetMapping("/refresh-auth-token")
    public ResponseEntity<String> refreshAuthToken(
            @RequestParam(value = "type", required = false, defaultValue = "push") String type) {

        String userKey = resolveUserKeyByType(type);
        return ResponseEntity.ok(unipayAuthService.refreshToken(userKey));
    }

    private String resolveUserKeyByType(String type) {
        if ("signatory".equalsIgnoreCase(type)) {
            return unipayUserKeyResolverService.resolveSignatoryUserKey(null);
        }
        return unipayUserKeyResolverService.resolvePushUserKey(null);
    }
}