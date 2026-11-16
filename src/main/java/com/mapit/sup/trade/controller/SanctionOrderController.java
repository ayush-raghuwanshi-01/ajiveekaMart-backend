package com.mapit.sup.trade.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.service.UnipayDisbursementService;
import com.mapit.sup.trade.dto.CreateRetrySanctionOrderRequest;
import com.mapit.sup.trade.dto.CreateRetrySanctionOrderResponse;
import com.mapit.sup.trade.dto.FailedRetryPaymentDto;
import com.mapit.sup.trade.dto.PushSanctionOrderResponse;
import com.mapit.sup.trade.dto.SanctionOrderDetailsDto;
import com.mapit.sup.trade.dto.UnipayBeneficiaryResponseDto;
import com.mapit.sup.trade.dto.UnipaySsoRedirectResponse;
import com.mapit.sup.trade.dto.UnipaySyncStatusResponse;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import com.mapit.sup.trade.service.RetryFailedPaymentService;
import com.mapit.sup.trade.service.SanctionOrderSerivce;

import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sanctionOrder")
public class SanctionOrderController {

    private final SanctionOrderSerivce sanctionOrderSerivce;
    private final UnipayDisbursementService unipayDisbursementService;
    private final RetryFailedPaymentService retryFailedPaymentService;
    
    public SanctionOrderController(SanctionOrderSerivce sanctionOrderSerivce,
            UnipayDisbursementService unipayDisbursementService,
            RetryFailedPaymentService retryFailedPaymentService) {
this.sanctionOrderSerivce = sanctionOrderSerivce;
this.unipayDisbursementService = unipayDisbursementService;
this.retryFailedPaymentService = retryFailedPaymentService;
}

    @GetMapping("/getSanctionOrders")
    public ResponseEntity<List<SanctionOrderDetailsDto>> getSanctionOrders() {
        return ResponseEntity.ok(sanctionOrderSerivce.getSanctionOrders());
    }

    @GetMapping("/getSanctionOrderMemberDetailBySONumber")
    public ResponseEntity<List<SanctionOrderMemberDetail>> getSanctionOrderMemberDetailBySONumber(
            @RequestParam(required = false, name = "sanctionOrderNumber") Long soNo) {
        if (soNo == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(
                sanctionOrderSerivce.getSanctionOrderMemberDetailBySONumber(soNo));
    }

    @PostMapping("/pushToUnipay")
    public ResponseEntity<PushSanctionOrderResponse> pushToUnipay(
            @RequestParam("sanctionOrderNumber") Long sanctionOrderNumber) {
        return ResponseEntity.ok(
                unipayDisbursementService.pushSanctionOrderToUnipay(sanctionOrderNumber, null));
    }

    @GetMapping("/buildSsoRedirectUrl")
    public ResponseEntity<UnipaySsoRedirectResponse> buildSsoRedirectUrl(
            @RequestParam("sanctionOrderNumber") Long sanctionOrderNumber) {
        return ResponseEntity.ok(
                unipayDisbursementService.buildUnipaySsoRedirectUrl(sanctionOrderNumber, null));
    }

    @PostMapping("/syncStatusFromUnipay")
    public ResponseEntity<UnipaySyncStatusResponse> syncStatusFromUnipay(
            @RequestParam("sanctionOrderNumber") Long sanctionOrderNumber) {
        return ResponseEntity.ok(
                unipayDisbursementService.syncSanctionOrderStatusFromUnipay(sanctionOrderNumber, null));
    }

    @GetMapping("/getUnipayBeneficiaryResponse")
    public ResponseEntity<List<UnipayBeneficiaryResponseDto>> getUnipayBeneficiaryResponse(
            @RequestParam("sanctionOrderNumber") Long sanctionOrderNumber) {
        return ResponseEntity.ok(
                unipayDisbursementService.getUnipayBeneficiaryResponse(sanctionOrderNumber, null));
    }
    
    @GetMapping("/failedPayments/eligible")
    public ResponseEntity<List<FailedRetryPaymentDto>> getEligibleFailedPayments() {
        return ResponseEntity.ok(retryFailedPaymentService.getEligibleFailedPayments());
    }

    @PostMapping("/failedPayments/retry")
    public ResponseEntity<CreateRetrySanctionOrderResponse>
            createRetrySanctionOrder(
                    @Valid
                    @org.springframework.web.bind.annotation.RequestBody
                    CreateRetrySanctionOrderRequest request) {

        return ResponseEntity.ok(
                retryFailedPaymentService.createRetrySanctionOrder(request));
    }

}
