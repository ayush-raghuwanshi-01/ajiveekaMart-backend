package com.mapit.sup.trade.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.bean.DemographyBean;
import com.mapit.sup.bean.ProfileBean;
import com.mapit.sup.constants.Constants;
import com.mapit.sup.custom.CommonData;
import com.mapit.sup.service.CommonService;
import com.mapit.sup.trade.dto.InventorySummaryReportDTO;
import com.mapit.sup.trade.dto.OrderSummaryReportDTO;
import com.mapit.sup.trade.dto.PaymentCollectionDTO;
import com.mapit.sup.trade.dto.PaymentDisbursementReportDto;
import com.mapit.sup.trade.dto.ProductPublishedReportDTO;
import com.mapit.sup.trade.dto.ShgRegistrationReportDTO;
import com.mapit.sup.trade.service.InventorySummaryReportService;
import com.mapit.sup.trade.service.OrderSummaryReportService;
import com.mapit.sup.trade.service.PaymentCollectionService;
import com.mapit.sup.trade.service.PaymentDisbursementService;
import com.mapit.sup.trade.service.ProductPublishedReportService;
import com.mapit.sup.trade.service.ShgRegistrationReportService;
import com.mapit.sup.util.SUPUtil;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/reports/**")
public class MisController {

    @Autowired
    private ShgRegistrationReportService shgRegistrationReportService;
    
    @Autowired
    private ProductPublishedReportService productPublishedReportService;
    
    @Autowired
    private InventorySummaryReportService inventorySummaryReportService;
    
    @Autowired
    private OrderSummaryReportService orderSummaryReportService;
    
    @Autowired
	private CommonService commonService;
    @Autowired
    private PaymentCollectionService paymentCollectionService;
    
    @Autowired
    private PaymentDisbursementService paymentDisbursementService;
    
    public static final Logger logger = LoggerFactory.getLogger(MisController.class);
    
    
    private String buildCompQuery(HttpServletRequest request) {

	    User user = SUPUtil.getUserDetail();
	    if (user == null) return "";

	    ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
	    String role = userProfileBean.getUser().getRole().getRoleCode();

	    DemographyBean parentDemography = CommonData.getInstance().demography
	            .get(userProfileBean.getOffice().getDemography().getDemoGraphyId());

	    if (parentDemography == null) return "";

	    Long demoId = parentDemography.getDemoGraphyId();
	    Long demoTypeId = parentDemography.getDemographyTypeBean().getDemograpgyTypeId();
	    
	    if ((role.contains(Constants.ROLE_DEPARTMENT)) || (role.contains(Constants.ROLE_WAREHOUSE))) {
	    if (demoTypeId == Constants.DEMOGRAPHY_TYPEID_DISTRICT) {
	        return " AND d_dist.demographyid = " + demoId;
	        
	    }

	    else if (demoTypeId == Constants.DEMOGRAPHY_TYPEID_BLOCK) {
	        return " AND d_blk.demographyid = " + demoId;
	    }
	    }
	   /* else if (role.contains(Constants.ROLE_SHG)) {
	    	User users = SUPUtil.getUserDetail();
	    	String username = users.getUsername();
	    	String clean = username.trim().replaceFirst("^!", "");
		    String number = clean.replaceAll("\\D", "");
		    return " AND d_blk.demographyid = " + demoId +
		    	       " AND sr.shg_group_code = " + number;

	    } */
	    
	    return "";
	}

  /*  @GetMapping("/shg")
    public ResponseEntity<Page<ShgRegistrationReportDTO>> getShgReport(
            @RequestParam(required = false) Integer fyId,
            @RequestParam(required = false) String shgName,
            @RequestParam(required = false) Integer districtId,
            @RequestParam(required = false) Integer blockId,
            @RequestParam(required = false) String status,
            Pageable pageable   
    ) {
        Page<ShgRegistrationReportDTO> data = shgRegistrationReportService.getShgReport(fyId, shgName, districtId, blockId, status, pageable);
        return ResponseEntity.ok(data);
    } */
    
    //**********************************************************************
    
    @GetMapping("/shg")
    public ResponseEntity<Page<ShgRegistrationReportDTO>> getShgReport(HttpServletRequest request,
            @RequestParam(required = false) Integer fyId,
            @RequestParam(required = false) String shgName,
            @RequestParam(required = false) Integer districtId,
            @RequestParam(required = false) Integer blockId,
            @RequestParam(required = false) String status,
            Pageable pageable   
    ) {
    	String compQuery = buildCompQuery(request);
    	
    	logger.info("MIS compQuery: {}", compQuery);
    	try {
        Page<ShgRegistrationReportDTO> data = shgRegistrationReportService.getShgReport(fyId, shgName, districtId, blockId, status, pageable, compQuery);
        return ResponseEntity.ok(data);
    	}catch (Exception e) {
    	    e.printStackTrace(); 
    	    throw new RuntimeException("Error fetching SHG report", e); 
    	}
    }
    
    
    //**********************************************************************
    
    
    @GetMapping("/productPublished")
    public ResponseEntity<Page<ProductPublishedReportDTO>> getProductPublishedReport(HttpServletRequest request,
            @RequestParam(required = false) String shgName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String memberType,
            @RequestParam(required = false) Integer fyId,
            
            Pageable pageable
    ) {
        String compQuery = buildCompQuery(request);
    	
    	logger.info("MIS compQuery: {}", compQuery);
    	
        Page<ProductPublishedReportDTO> data = productPublishedReportService.fetchProductPublishedReport(shgName, status,memberType, fyId,pageable,compQuery);
        return ResponseEntity.ok(data);
    }
    
    @GetMapping("/inventorySummary")
    public ResponseEntity<Page<InventorySummaryReportDTO>> getInventorySummaryReport(HttpServletRequest request,
            @RequestParam(required = false) String shgName,
            @RequestParam(required = false) String warehouseFilter,
            @RequestParam(required = false) Integer warehouseId,
            @RequestParam(required = false) Integer fyId,
            Pageable pageable
    ) {
        String compQuery = buildCompQuery(request);
    	
    	logger.info("MIS compQuery: {}", compQuery);
        return ResponseEntity.ok(
        		inventorySummaryReportService.getInventorySummaryReport(shgName, warehouseFilter, warehouseId,fyId, pageable,compQuery)
        );
    }
    
    @GetMapping("/orderSummary")
    public ResponseEntity<Page<OrderSummaryReportDTO>> getOrderSummaryReport(HttpServletRequest request,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(required = false) Integer orderId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer fyId,
            Pageable pageable
    ) {
        String compQuery = buildCompQuery(request);
    	
    	logger.info("MIS compQuery: {}", compQuery);
        return ResponseEntity.ok(
        		orderSummaryReportService.getOrderSummaryReport(orderStatus, orderId, search,fyId, pageable, compQuery)
        );
    }
    
    
    @GetMapping("/paymentCollection")
    public ResponseEntity<Page<PaymentCollectionDTO>> getPaymentCollectionReport(
            HttpServletRequest request,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String financialYear,
            Pageable pageable
    ) {

        String compQuery = buildCompQuery(request);

        logger.info("Payment Collection compQuery: {}", compQuery);

        return ResponseEntity.ok(
                paymentCollectionService.getPaymentCollectionReport(
                		search,
                        financialYear,
                        pageable,
                        compQuery
                )
        );
    }
    
    
    @GetMapping("/paymentDisbursement")
    public ResponseEntity<Page<PaymentDisbursementReportDto>> getPaymentDisbursementReport(
            HttpServletRequest request,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) Long blockId,
            @RequestParam(required = false) String financialYear,
            Pageable pageable
    ) {

        String compQuery = buildCompQuery(request);

        logger.info("Payment Disbursement compQuery: {}", compQuery);

        return ResponseEntity.ok(
                paymentDisbursementService.getPaymentDisbursementReport(
                        search,
                        districtId,
                        blockId,
                        financialYear,
                        pageable,
                        compQuery
                )
        );
    }
}
