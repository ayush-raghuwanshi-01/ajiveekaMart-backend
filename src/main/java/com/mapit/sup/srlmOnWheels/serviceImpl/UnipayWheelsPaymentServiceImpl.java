package com.mapit.sup.srlmOnWheels.serviceImpl;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mapit.sup.entity.Users;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.srlmOnWheels.dto.UniPayIWheelsInitiateResponse;
import com.mapit.sup.srlmOnWheels.entity.ServiceProvider;
import com.mapit.sup.srlmOnWheels.entity.ServiceProviderSamagra;
import com.mapit.sup.srlmOnWheels.entity.ServiceProviderServices;
import com.mapit.sup.srlmOnWheels.entity.WheelsUniPayRequest;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderSamagraRepository;
import com.mapit.sup.srlmOnWheels.repository.ServiceProviderServicesRepository;
import com.mapit.sup.srlmOnWheels.repository.WheelsUniPayRequestRepository;
import com.mapit.sup.srlmOnWheels.service.UnipayWheelsPaymentService;
import com.mapit.sup.trade.config.UniPayProperties;
import com.mapit.sup.trade.dto.UniPayInitiateResponse;
import com.mapit.sup.util.UniPayAesUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class UnipayWheelsPaymentServiceImpl implements UnipayWheelsPaymentService {

    private static final Logger log = LoggerFactory.getLogger(UnipayWheelsPaymentServiceImpl.class);

    @Autowired
    private UniPayProperties props; 

    @Autowired
    private ServiceProviderServicesRepository spServicesRepo;

    @Autowired
    private WheelsUniPayRequestRepository reqRepo;
    
    @Autowired
    private ServiceProviderSamagraRepository spSamagraRepository;
        
    @Autowired
    private ServiceProviderRepository serviceProviderRepository;
    
    @Autowired
    private UserRepository userRepository;

    private volatile UniPayAesUtil aes;
    private volatile String aesKeyCache;
    private volatile String aesIvCache;

    private UniPayAesUtil aes() {
        String key = trim(props.getEncryptionKey());
        String iv  = trim(props.getIv());

        if (aes == null || !safeEq(key, aesKeyCache) || !safeEq(iv, aesIvCache)) {
            aes = new UniPayAesUtil(key, iv);
            aesKeyCache = key;
            aesIvCache  = iv;
        }
        return aes;
    }

    @Override
    public UniPayIWheelsInitiateResponse initiatePayment(Long spServiceId, String createdBy, HttpServletRequest request) throws Exception {

        // 1. Fetch SP Service Record
        ServiceProviderServices serviceRecord = spServicesRepo.findById(spServiceId)
                .orElseThrow(() -> new RuntimeException("SP Service not found: " + spServiceId));

        if (serviceRecord.getServiceProvider() == null) {
            throw new RuntimeException("Service Provider details not found for service: " + spServiceId);
        }

        // 2. Generate Unique Tokens
        String applicationNumber = String.valueOf(spServiceId);
        String applicationRef = "WHL" + System.currentTimeMillis();

    
        ServiceProvider sp = serviceRecord.getServiceProvider();
        String spId = String.valueOf(sp.getId());
        
        Optional<Users> o = userRepository.findById(sp.getUserId());
        Users user = null;
        if(o.isPresent()) {
            user = o.get();
        }   
        if (user == null) throw new RuntimeException("User not found for id: " + sp.getUserId());
       
        String spName = user.getName();
        
       
        String spEmail = "";
        Optional<ServiceProviderSamagra> spSamagra = spSamagraRepository.findByServiceProviderId(sp.getId());
        if (spSamagra.isPresent() && spSamagra.get().getEmailId() != null) {
            spEmail = spSamagra.get().getEmailId();
        }
        
        String spMobile = sp.getMobileNo();
        BigDecimal amount = BigDecimal.valueOf(serviceRecord.getSubscriptionAmount());

        String plain =
                trim(props.getServiceKey()) + "|" +
                nz(spName) + "|" +
                spId + "|" +
                nz(props.getCountry()) + "|" +
                nz(props.getDefaultState()) + "|" +
                nz(props.getDefaultCity()) + "|" +
                nz(props.getDefaultAddress()) + "|" +
                nz(props.getDefaultPincode()) + "|" +
                nz(spEmail) + "|" +
                nz(spMobile) + "|" +
                (amount != null ? amount.toPlainString() : "0") + "|" +
                applicationNumber + "|" +
                applicationRef + "|" +
                nz(props.getPaymentForCode()) + "|" +
                nz(props.getReturnUrl()) + "|" + 
                nz(props.getOtherParameters()) + "|" +
                nz(props.getPaymentType()) + "|" +
                nz(props.getActionId()) + "|" +
                nz(props.getSocietyCode()) + "|" +
                nz(props.getOfficeName()) +
                "|||||";

        String encRequest = aes().encrypt(plain);

        // 5. Save Request Log to DB
        WheelsUniPayRequest req = new WheelsUniPayRequest();
        req.setSpServiceId(spServiceId);
        req.setApplicationNumber(applicationNumber);
        req.setApplicationRefNumber(applicationRef);
        
        req.setSpId(spId);
        req.setSpName(spName);
        req.setEmail(spEmail);
        req.setMobile(spMobile);
        req.setAmount(amount);

        req.setEncRequest(encRequest);
        req.setPlainRequest(plain);                  
        req.setServiceKey(trim(props.getServiceKey()));
        req.setSocietyCode(nz(props.getSocietyCode()));
        req.setStatus("INITIATED");
        req.setResponseStatus("PENDING");            
        req.setFinancialYear(finYearNow());          
        req.setCreatedBy(createdBy);

        reqRepo.save(req);

        log.info("WHEELS UNIPAY initiate saved: reqId={}, spServiceId={}, appRef={}, amount={}",
                req.getId(), spServiceId, applicationRef, amount);

        // 6. Return response to Frontend
        UniPayIWheelsInitiateResponse resp = new UniPayIWheelsInitiateResponse();
        resp.setActionUrl(props.getActionUrl());
        resp.setEncRequest(encRequest);
        resp.setServiceKey(trim(props.getServiceKey()));
        resp.setServiceProviderServiceId(String.valueOf(spServiceId)); 
        resp.setApplicationRefNumber(applicationRef);
        resp.setStatus(true);
        resp.setMessage("Payment initiated successfully.");
        return resp;
    }

    // ================= UTILS =================
    private static String trim(String s) { return s == null ? null : s.trim(); }
    private static String nz(Object o) { return o == null ? "" : String.valueOf(o).trim(); }
    private static boolean safeEq(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }
    
    private static String finYearNow() {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH) + 1;
        int fyStart = (month >= 4) ? year : year - 1;
        int fyEnd = fyStart + 1;
        return fyStart + "-" + String.valueOf(fyEnd).substring(2);
    }
}