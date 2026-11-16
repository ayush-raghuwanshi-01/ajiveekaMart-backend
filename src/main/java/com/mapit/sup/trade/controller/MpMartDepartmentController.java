package com.mapit.sup.trade.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mapit.sup.bean.DemographyBean;
import com.mapit.sup.bean.ProfileBean;
import com.mapit.sup.bean.ResponseObject;
import com.mapit.sup.bean.ShgBean;
import com.mapit.sup.bean.SrlmSHGMemberBean;
import com.mapit.sup.bean.SrlmShgBean;
import com.mapit.sup.bean.SulmShgBean;
import com.mapit.sup.bean.WCDShgBean;
import com.mapit.sup.constants.Constants;
import com.mapit.sup.custom.CommonData;
import com.mapit.sup.entity.SHGRegistrationDetails;
import com.mapit.sup.entity.SrlmShgMember;
import com.mapit.sup.json.ResponseDataTableJson;
import com.mapit.sup.repository.SchoolSessionMasterConfigRepository;
import com.mapit.sup.repository.ShgRegistrationDetailsRepository;
import com.mapit.sup.repository.SrlmShgMemberRepository;
import com.mapit.sup.repository.UserRepository;
import com.mapit.sup.service.CommonService;
import com.mapit.sup.service.SHGService;
import com.mapit.sup.srlmOnWheels.dto.ApprovalRequestDto;
import com.mapit.sup.srlmOnWheels.dto.DistrictServiceRequestListDto;
import com.mapit.sup.srlmOnWheels.dto.ServiceApprovalRequestDTO;
import com.mapit.sup.srlmOnWheels.dto.ServiceProviderDTO;
import com.mapit.sup.trade.bean.ActivityCategoryBean;
import com.mapit.sup.trade.bean.ActivityListBean;
import com.mapit.sup.trade.bean.ActivitySubCategorybean;
import com.mapit.sup.trade.bean.CategoryBean;
import com.mapit.sup.trade.bean.ListBean;
import com.mapit.sup.trade.bean.ProductMappingBean;
import com.mapit.sup.trade.bean.ProductMasterBean;
import com.mapit.sup.trade.bean.ProductSHGMemberMappingBean;
import com.mapit.sup.trade.bean.ProductSupplierMappingBean;
import com.mapit.sup.trade.bean.RequirementBean;
import com.mapit.sup.trade.bean.RequirementStatusBean;
import com.mapit.sup.trade.bean.ShgSrlmMemberActivityBean;
import com.mapit.sup.trade.bean.UnitBean;
import com.mapit.sup.trade.dto.PincodeLookupResponse;
import com.mapit.sup.trade.entity.Customer;
import com.mapit.sup.trade.entity.ProductSupplierAttribute;
import com.mapit.sup.trade.entity.RequirementStatus;
import com.mapit.sup.trade.json.MemberActivityListJson;
import com.mapit.sup.trade.json.SRLMSHGDescriptionListJson;
import com.mapit.sup.trade.json.SRLMSHGProducListJson;
import com.mapit.sup.trade.json.ServiceProviderListJson;
import com.mapit.sup.trade.repository.CategoryRepository;
import com.mapit.sup.trade.repository.RequirementStatusRepository;
import com.mapit.sup.trade.service.CategoryService;
import com.mapit.sup.trade.service.CustomerService;
import com.mapit.sup.trade.service.MpMartService;
import com.mapit.sup.trade.service.ProductMasterService;
import com.mapit.sup.trade.service.ProductSupplierService;
import com.mapit.sup.trade.service.UnitService;
import com.mapit.sup.trade.serviceimpl.PincodeDbLookupService;
import com.mapit.sup.util.SUPUtil;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/department/*")
public class MpMartDepartmentController {
	public static final Logger logger = LoggerFactory.getLogger(MpMartDepartmentController.class);

	private User user;

	@Autowired
	private CategoryRepository categoryRepository;
	@Autowired
	ProductSupplierService productSupplierService;
	@Autowired
	private CategoryService categoryService;
	@Autowired
	private UnitService unitService;
	@Autowired
	RequirementStatusRepository requirementStatusRepository;
	@Autowired
	private ModelMapper modelMapper;
	@Autowired
	private CustomerService customerService;
	@Autowired
	SHGService sHGService;
	@Autowired
	SrlmShgMemberRepository srlmShgMemberRepository;
	
	@Autowired
    private ShgRegistrationDetailsRepository shgRegistrationDetailsRepository;

	@Value("${applicationDeploymentServerName}")
	private String applicationDeploymentServerName;

	@Autowired
	private CommonService commonService;
	@Autowired
	UserRepository userRepository;

	@Autowired
	MpMartService mpMartService;

	@Autowired
	ProductMasterService productMasterService;

	@Autowired
	PincodeDbLookupService pincodeDbLookupService;

	@Autowired
	SchoolSessionMasterConfigRepository schoolSessionMasterConfigRepository;

	@Value("${sbi.payment.unsigned.file.path}")
	private String unsignedFilePath;

	@Value("${sbi.payment.signed.file.path}")
	private String signedFilePath;

	public String getApplicationDeploymentServerName() {
		return applicationDeploymentServerName;
	}

	public void setApplicationDeploymentServerName(String applicationDeploymentServerName) {
		this.applicationDeploymentServerName = applicationDeploymentServerName;
	}

	@RequestMapping(value = "fetchSHGByNameOrCodeForProductMapping", method = RequestMethod.GET)
	@ResponseBody
	public List<String> fetchSupplierByNameOrCode(@RequestParam(value = "query") String query,
			HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		if (user != null)
			logger.info("User - {}, Role - {} - Fetching fetchSHGByNameOrCodeForProductMapping", user.getUsername(),
					user.getAuthorities());
		ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
		List<String> shgList = Collections.emptyList();

		String requestParamEntityType = request.getParameter("entityType");
		String entityType = null;

		if (requestParamEntityType != null) {
			entityType = requestParamEntityType;
		} else {
			Object o = request.getSession().getAttribute("entityType");
			if (o != null) {
				String entityTypeFromSession = (String) o;
				if (entityTypeFromSession != null) {
					entityType = entityTypeFromSession;
				}
			}
		}
//		String entityType = request.getParameter("entityType") != null ? request.getParameter("entityType")
//				: request.getSession().getAttribute("entityType").toString();
		if (entityType != null && !entityType.isEmpty()) {
			shgList = mpMartService.getAllSHGByNameOrCodeForProductMapping(userProfileBean, query, entityType);
		}
		return shgList;
	}

	@RequestMapping(value = "addShgInBucket2", method = RequestMethod.GET)
	@ResponseBody
	public ResponseObject addShgInSulmBucket(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - fetch fetchSchoolShgBucketData", user.getUsername(), user.getAuthorities());
		String ShgCodeStr = SUPUtil.decryptParam(request.getParameter("ShgCode"));

		ResponseObject response = new ResponseObject();
		try {
			ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
			String errorMsg = "";
			if (userProfileBean != null && userProfileBean.getOffice().getSubDepartment().getSubDepartmentCode()
					.equalsIgnoreCase(Constants.DEPARTMENT_CODE_SRLM)) {
				SrlmShgBean shgBean = new SrlmShgBean();

				String groupCode = SUPUtil.getBetweenStrings(ShgCodeStr, "[", "]");
				shgBean.setShgGroupCode(groupCode);
				// @ errorMsg=bucketSchoolShgService.updateSrlmShg(request,userProfileBean,
				// shgBean);

			} else if (userProfileBean != null && userProfileBean.getOffice().getSubDepartment().getSubDepartmentCode()
					.equalsIgnoreCase(Constants.DEPARTMENT_CODE_SULM)) {
				SulmShgBean shgBean = new SulmShgBean();

				String groupCode = SUPUtil.getBetweenStrings(ShgCodeStr, "[", "]");
				shgBean.setShgGroupCode(groupCode);
				// @ errorMsg=bucketSchoolShgService.updateSulmShg(request,userProfileBean,
				// shgBean);
			} else if (userProfileBean != null && userProfileBean.getOffice().getSubDepartment().getSubDepartmentCode()
					.equalsIgnoreCase(Constants.DEPARTMENT_CODE_WCD)) {
				WCDShgBean shgBean = new WCDShgBean();

				String groupCode = SUPUtil.getBetweenStrings(ShgCodeStr, "[", "]");
				shgBean.setShgGroupCode(groupCode);
				// @ errorMsg=bucketSchoolShgService.updateWCDShg(request,userProfileBean,
				// shgBean);
			}

			if (errorMsg != null) {
				response.setErrorMessage(errorMsg);
				logger.error("User - {}, Role - {} - {}", user.getUsername(), user.getAuthorities(), errorMsg);
			} else {
				response.setSuccessMessage("SHG selected successfully.");
				logger.info("User - {}, Role - {} - SHG selected successfully.", user.getUsername(),
						user.getAuthorities());
			}
		} catch (Exception e) {
			String errorMsgEx = e.getMessage();
			logger.error("User - {}, Role - {} - {}", user.getUsername(), user.getAuthorities(), errorMsgEx);
		}
		return response;
	}

	@GetMapping(value = "fetchCategories")
	public List<CategoryBean> fetchCategories(HttpServletRequest request) {

		List<CategoryBean> categoryList = categoryService.getAllParentCategories();// .stream().filter(c ->
																					// c.getIsFeatured()!=null &&
																					// c.getIsFeatured().equals(1)).collect(Collectors.toList());
		logger.info("--------------->" + new Gson().toJson(categoryList));
		return categoryList;
	}

	@GetMapping(value = "fetchUnits")
	public List<UnitBean> fetchUnits(HttpServletRequest request) {

		List<UnitBean> unitList = unitService.getAllUnits();// .stream().filter(c -> c.getIsFeatured()!=null &&
															// c.getIsFeatured().equals(1)).collect(Collectors.toList());
		logger.info("--------------->" + new Gson().toJson(unitList));
		return unitList;
	}

	@GetMapping(value = "fetchSubCategories")
	public List<CategoryBean> fetchSubCategories(HttpServletRequest request) {
		Long parentId = Long.parseLong(request.getParameter("categoryId"));
		System.out.println(parentId + "=parentId");
		List<CategoryBean> categoryList = categoryService.getAllChildCategories(parentId);// .stream().filter(c ->
																							// c.getIsFeatured()!=null
																							// &&
																							// c.getIsFeatured().equals(1)).collect(Collectors.toList());
		logger.info("--------------->" + new Gson().toJson(categoryList));
		return categoryList;
	}

	@GetMapping(value = "fetchProductList")
	public List<ProductMasterBean> fetchProductList(HttpServletRequest request) {
		Long subCategoryId = Long.parseLong(request.getParameter("categoryId"));
		String ShgCodeStr = SUPUtil.decryptParam(request.getParameter("shgGroupCode"));
		String groupCode = SUPUtil.getBetweenStrings(ShgCodeStr, "[", "]");
		List<ProductMasterBean> productList = productMasterService.getProductMasterList(subCategoryId, groupCode);
		return productList;
	}

	@RequestMapping(value = "setEntityType", method = RequestMethod.GET)
	public String setEntityType(HttpServletRequest request) {
		String et = request.getParameter("entityType");
		if (et != null) {
			request.getSession().setAttribute("entityType", et);
			return null;
		} else {
			return "No Data Found In Request";
		}
	}

/*	@RequestMapping(value = "fetchSHGDetails", method = RequestMethod.GET)
	public Object fetchSHGDetails(HttpServletRequest request) {
		try {
			System.out.println("=== fetchSHGDetails CALLED ===");

			String encParam = request.getParameter("shgGroupCode");
			System.out.println("RAW PARAM = " + encParam);

			String shgCodeStr = SUPUtil.decryptParam(encParam);
			System.out.println("DECRYPTED STRING = " + shgCodeStr);

			Long sessionId = 0L;

			String et = null;
			if (request.getParameter("entityType") != null) {
				et = request.getParameter("entityType");
			} else if (request.getSession().getAttribute("entityType") != null) {
				et = request.getSession().getAttribute("entityType").toString();
			}

			String groupCode = null;
			if (shgCodeStr != null && shgCodeStr.contains("[")) {
				groupCode = SUPUtil.getBetweenStrings(shgCodeStr, "[", "]");
			} else {
				groupCode = shgCodeStr;
			}

			System.out.println("FINAL groupCode = " + groupCode);

			if ("3".equals(et)) {
				// SHG
				ShgBean shgBean = sHGService.fetchShg(2L, groupCode, sessionId);
				if ("Yes".equalsIgnoreCase(shgBean.getIsData())) {
					return shgBean.getSrlm();
				}
				return new SrlmShgBean();
			} else if ("2".equals(et)) {
				// FPO
				return sHGService.getSrlmFpoBean(groupCode);
			} else if ("1".equals(et)) {
				// PG
				return sHGService.getSrlmPgBean(groupCode);
			}
		} catch (Exception e) {
			logger.info("------Data not found--------->" + e.getMessage(), e);
			e.printStackTrace();
		}
		return null;
	}
	*/
	//*********************************user based shg search******************************
	

	@RequestMapping(value = "fetchSHGDetails", method = RequestMethod.GET)
	public Object fetchSHGDetails(HttpServletRequest request) {

		try {
	        System.out.println("=== fetchSHGDetails CALLED ===");

	        // 1️ Get encrypted SHG group code
	        String encParam = request.getParameter("shgGroupCode");
	        System.out.println("RAW PARAM = " + encParam);

	        String shgCodeStr = SUPUtil.decryptParam(encParam);
	        Long sessionId = 0L;

	        // 2️ Get entity type
	        String et = request.getParameter("entityType");
	        if (et == null && request.getSession().getAttribute("entityType") != null) {
	            et = request.getSession().getAttribute("entityType").toString();
	        }

	        // 3️ Extract group code
	        String groupCode = shgCodeStr != null && shgCodeStr.contains("[")
	                ? SUPUtil.getBetweenStrings(shgCodeStr, "[", "]")
	                : shgCodeStr;

	        if (!"3".equals(et)) {
	            return null;
	        }

	        // 2️ Get logged-in department user demography (if exists)
	        DemographyBean userDemography = null;
	        Long userDemoType = null;

	        ProfileBean profile = commonService.getLoggedInUserDetails(
	                SUPUtil.getUserDetail(), request);
	        

	        if (profile != null && profile.getOffice() != null) {
	            userDemography = CommonData.getInstance().demography
	                    .get(profile.getOffice().getDemography().getDemoGraphyId());
	            userDemoType = userDemography.getDemographyTypeBean()
	                    .getDemograpgyTypeId();
	        }

	        // 3️ Fetch SHG 
	        ShgBean shgBean = sHGService.fetchShg(2L, groupCode, sessionId);

	        // Invalid SHG Code
	        if (!"Yes".equalsIgnoreCase(shgBean.getIsData())) {
	            return shgBean;
	        }

	        SrlmShgBean shg = shgBean.getSrlm();

	        // 4️ SHG demography (block/district/state)
	        DemographyBean shgBlock = null;

	        if (shg.getLocation() != null && shg.getLocation().getBlock() != null) {
	            shgBlock = CommonData.getInstance().demography
	                    .get(shg.getLocation().getBlock().getDemoGraphyId());
	            System.out.println(
	                    "SHG BLOCK ID = " + shg.getLocation().getBlock().getDemoGraphyId());
	        }

	        if (shgBlock == null) {
	            ShgBean err = new ShgBean();
	            err.setIsData("NA");
	            err.setErrorMessage("Unable to determine SHG location.");
	            return err;
	        }

	        // 5️ SHG user → allow own SHG
	        if (userDemography == null) {
	            shg.setSessionId(sessionId);
	            return shg;
	        }

	        // 6️ Authorization check
	        boolean canAccess = false;
	        System.out.println("===== AUTH DEBUG =====");

	        System.out.println("USER DEMO TYPE = " + userDemoType);

	        System.out.println("USER BLOCK DEMO ID = " +
	                (userDemography != null ? userDemography.getDemoGraphyId() : "null"));

	        System.out.println("SHG BLOCK DEMO ID = " +
	                (shg.getLocation() != null && shg.getLocation().getBlock() != null
	                        ? shg.getLocation().getBlock().getDemoGraphyId()
	                        : "null"));


	        if (userDemoType == 1) { // STATE
	            canAccess = shg.getLocation().getState() != null &&
	                    Objects.equals(
	                            shg.getLocation().getState().getDemoGraphyId(),
	                            userDemography.getDemoGraphyId());

	        } else if (userDemoType == 3) { // DISTRICT
	            canAccess = shg.getLocation().getDistrict() != null &&
	                    Objects.equals(
	                            shg.getLocation().getDistrict().getDemoGraphyId(),
	                            userDemography.getDemoGraphyId());

	        } else if (userDemoType == 6) { // BLOCK
	            canAccess = shg.getLocation().getBlock() != null &&
	                    Objects.equals(
	                            shg.getLocation().getBlock().getDemoGraphyId(),
	                            userDemography.getDemoGraphyId());
	        }

	        // 7️ Access denied (other block SHG)
	        if (!canAccess) {
	            ShgBean deny = new ShgBean();
	            deny.setIsData("NA");
	            deny.setErrorMessage(
	                    "You are not authorized to view SHGs of another block.");
	            return deny;
	        }

	       /* // 8️ Allowed
	        shg.setSessionId(sessionId);
	        return shg;*/
	        
	     //   REGISTRATION CHECK (NEW LOGIC)
	        SHGRegistrationDetails regBean =
	        		shgRegistrationDetailsRepository.findByShgGroupCode(groupCode);

	        if (regBean == null) {
	            ShgBean notRegistered = new ShgBean();
	            notRegistered.setIsData("NA");
	            notRegistered.setErrorMessage(
	                    "This SHG is not registered.");
	            return notRegistered;
	        }
	        
	        if (regBean.getIsApprovedByState() == null 
	                || regBean.getIsApprovedByState()!= 1) {

	            ShgBean notApproved = new ShgBean();
	            notApproved.setIsData("NA");
	            notApproved.setErrorMessage(
	                    "SHG requires Admin approval to proceed.");
	            return notApproved;
	        }

	        // 6️ SUCCESS → return registered SHG data
	        //logger.info("regBean : {}",  regBean);
	        //return regBean;
	        if (Objects.equals(shg.getShgGroupCode(), regBean.getShgGroupCode())) {
	        	logger.info("shg.getShgGroupCode() is: {}", shg.getShgGroupCode());
	        	 logger.info("regBean.getShgGroupCode() is: {}", regBean.getShgGroupCode());
	            return shg;
	        }
	        else {
	            logger.warn("Group code mismatch. SHG={}, REG={}",
	                    shg.getShgGroupCode(),
	                    regBean.getShgGroupCode());
	        }

	    } catch (Exception e) {
	        logger.error("Error in fetchSHGDetails", e);
	    }

	    return null;
	}



	//***************************************************************************

	/*
	 * @RequestMapping(value = "fetchSHGDetails", method = RequestMethod.GET) public
	 * Object fetchSHGDetails(HttpServletRequest request) { String
	 * fetchDefaultSessionId =
	 * schoolSessionMasterConfigRepository.fetchDefaultSessionId(); try {
	 * System.out.println("Call"); String ShgCodeStr =
	 * SUPUtil.decryptParam(request.getParameter("shgGroupCode"));
	 * System.out.println(ShgCodeStr);
	 * 
	 * //Long sessionId = Long.parseLong(request.getParameter("sessionId")); Long
	 * sessionId = Long.valueOf(fetchDefaultSessionId);
	 * //System.out.println(sessionId);
	 * 
	 * String et = request.getParameter("entityType") != null ?
	 * request.getParameter("entityType") :
	 * request.getSession().getAttribute("entityType").toString(); String groupCode
	 * = SUPUtil.getBetweenStrings(ShgCodeStr, "[", "]"); if (et.equals("3")) {
	 * SrlmShgBean bean = new SrlmShgBean(); ShgBean shgBean =
	 * sHGService.fetchShg(2L, groupCode, sessionId); if
	 * ("Yes".equals(shgBean.getIsData())) { return shgBean.getSrlm(); } return
	 * bean; } else if (et.equals("2")) { return
	 * sHGService.getSrlmFpoBean(groupCode); } else if (et.equals("1")) { return
	 * sHGService.getSrlmPgBean(groupCode); } } catch (Exception e) {
	 * logger.info("------Data not found--------->" + e.getMessage()); } return
	 * null; }
	 */
	@RequestMapping(value = "fetchSHGDetailsToSHow", method = RequestMethod.GET)
	public SrlmShgBean fetchSHGDetailsToSHow(HttpServletRequest request) {
		try {
			System.out.println("Call");
			String ShgCodeStr = SUPUtil.decryptParam(request.getParameter("shgGroupCode"));
			Long sessionId = Long.parseLong(request.getParameter("sessionId"));
			SrlmShgBean bean = new SrlmShgBean();
			ShgBean shgBean = sHGService.fetchShg(2L, ShgCodeStr, sessionId);
			if ("Yes".equals(shgBean.getIsData())) {
				return shgBean.getSrlm();
			}

			return bean;
		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.info("------Data not found--------->");

		}
		return null;
	}

	@RequestMapping(value = "/shgProductMapping", method = RequestMethod.GET)
	public ModelAndView shgProductMapping(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/shgProductMapping");
		return modelAndView;

	}

	@RequestMapping(value = "/submitProductMapping", method = RequestMethod.POST)

	public ResponseObject submitProductMapping(ProductMappingBean productMappingBean,
			HttpServletRequest httpServletRequest) throws Exception {
		
		long checkIfExist = mpMartService.checkIfProductExist(productMappingBean); //check if product is already mapped with same shg and category
		
		if(checkIfExist == 1) {
			ResponseObject response = new ResponseObject();
			response.setErrorMessage("This Product is already mapped,please select another product");
			return response;
			
		}

		logger.info("Inside  submitProductMapping method");
		user = SUPUtil.getUserDetail();
		ResponseObject response = new ResponseObject();
		try {

			String errorMsg = productMasterService.submitSHGProductMapping(productMappingBean);

			if (errorMsg != null) {
				logger.error(errorMsg);
				response.setErrorMessage(errorMsg);
				return response;
			}
			response.setSuccessMessage("Product Mapping Created Successfully.");
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrorMessage("There is some problem while processing your request, Please try again later.");
		}

		return response;
	}

	@RequestMapping(value = "/shgProductMappingApproval", method = RequestMethod.GET)
	public ModelAndView shgProductMappingApproval(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/viewSHGProductList");
		return modelAndView;

	}

	@RequestMapping(value = "/shgProductMappingList", method = RequestMethod.GET)
	public ModelAndView shgProductMappingList(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/viewSHGProductListBlock");
		return modelAndView;

	}

	@RequestMapping(value = "/fetchMyProductMappingList", method = RequestMethod.GET)
	@ResponseBody
	public String fetchMyProductMappingList(HttpServletRequest request) throws Exception {

		user = SUPUtil.getUserDetail();
		SRLMSHGProducListJson jsonResponse = new SRLMSHGProducListJson();

		int rowCounts = 0;
		List<ProductSupplierMappingBean> bean = new ArrayList<>();

		try {
			String searchBoxVal = request.getParameter("searchBoxVal");
			String dispStatus = request.getParameter("dispStatus");

			// ✅ only this logic matters
			String shgGroupCode = SUPUtil.getShgGroupCodeFromLogin(user != null ? user.getUsername() : null);

			Map<String, String> requestMap = new LinkedHashMap<>();
			requestMap.put("searchBoxVal", searchBoxVal);
			requestMap.put("dispStatus", dispStatus);
			requestMap.put("shgGroupCode", shgGroupCode);

			// paging + sorting
			String sSortCol = request.getParameter("iSortCol_0");
			String sSortDir = request.getParameter("sSortDir_0");
			String sColName = request.getParameter("mDataProp_" + sSortCol);

			Integer pageNumber = 0;
			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
			if (request.getParameter("iDisplayStart") != null) {
				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
			}

//			Sort sort;
//			if (sColName != null) {
//				sort = StringUtils.equals("asc", sSortDir) ? Sort.by(Direction.ASC, sColName);
//						: Sort.by(Direction.DESC, sColName);
//			} else {
//				sort = Sort.by(Direction.DESC, "id");
//			}

			Sort sort;
			if (sColName != null) {
			    sort = StringUtils.equals("asc", sSortDir) ? 
			        Sort.by(Direction.ASC, sColName)
			        : Sort.by(Direction.DESC, sColName);
			} else {
			    sort = Sort.by(Direction.DESC, "id");
			}
			
			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);

			// ✅ no group code => return empty
			if (shgGroupCode != null) {
				rowCounts = mpMartService.getMySHGProductListCount(pageable, null, requestMap);
				if (rowCounts > 0) {
					bean = mpMartService.getMySHGProductList(pageable, null, requestMap);
				}
			}

		} catch (Exception e) {
			logger.error("User - " + (user != null ? user.getUsername() : "NA") + ", Role - "
					+ (user != null ? user.getAuthorities() : "NA") + " - " + e.getMessage(), e);
		}

		jsonResponse.setiTotalDisplayRecords(rowCounts);
		jsonResponse.setiTotalRecords(rowCounts);
		jsonResponse.setAaData(bean);

		return new GsonBuilder().setPrettyPrinting().create().toJson(jsonResponse);
	}

	@RequestMapping(value = "/fetchSRLMSHGsProductList", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)

	@ResponseBody
	public String fetchSRLMSHGsProductList(HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();

		SRLMSHGProducListJson jsonResponse = new SRLMSHGProducListJson();

		try {

			String searchBoxVal = request.getParameter("searchBoxVal");
			String isStitchingUniform = request.getParameter("isStitchingUniform");
			String dispStatus = request.getParameter("dispStatus");
			String district = request.getParameter("district");
			String localbody = request.getParameter("localbody");
			String block = request.getParameter("block");
			int rowCounts = 0;

			Map<String, String> requestMap = new LinkedHashMap<String, String>();
			requestMap.put("searchBoxVal", searchBoxVal);
			requestMap.put("isStitchingUniform", isStitchingUniform);
			requestMap.put("dispStatus", dispStatus);
			requestMap.put("district", district);
			requestMap.put("localbody", localbody);
			requestMap.put("block", block);

			String sSortCol = request.getParameter("iSortCol_0");
			String sSortDir = request.getParameter("sSortDir_0");
			String sColName = request.getParameter("mDataProp_" + sSortCol);

			// Fetch the page number from client
			Integer pageNumber = 0;

			// Fetch Page display length
			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));

			if (null != request.getParameter("iDisplayStart")) {
				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
			}

			Sort sort = null;
			if (sColName != null) {
				if (StringUtils.equals("asc", sSortDir)) {
					sort = Sort.by(Direction.ASC, sColName);
				} else {
					sort = Sort.by(Direction.DESC, sColName);
				}
			} else {
				sort = Sort.by(Direction.DESC, "id");// default sorting
			}
			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
			List<ProductSupplierMappingBean> bean = new ArrayList<>();
			if (user != null) {
				ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
				rowCounts = mpMartService.getSRLMSHGsProductListCount(pageable, userProfileBean, requestMap);
				if (rowCounts > 0) {
					bean = mpMartService.getSRLMSHGsProductList(pageable, userProfileBean, requestMap);
				}
			}
			jsonResponse.setiTotalDisplayRecords(rowCounts);
			jsonResponse.setiTotalRecords(rowCounts);
			jsonResponse.setAaData(bean);
		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
		}
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String responseJson = gson.toJson(jsonResponse);
		return responseJson;
	}

	@RequestMapping(value = "updateShgProductList", method = RequestMethod.GET)
	@ResponseBody
	public ResponseObject updateShgProductList(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		// String shgCode = SUPUtil.decryptParam(request.getParameter("shgCode"));
		String shgCode = request.getParameter("shgCode");
		String approveRemark = request.getParameter("approveRemark");

		String decision = request.getParameter("decision");

		Map<String, String> requestMap = new LinkedHashMap<String, String>();
		requestMap.put("shgCode", shgCode);
		requestMap.put("approveRemark", approveRemark);
		requestMap.put("decision", decision);

		// {shgCode
//		logger.info("User - {}, Role - {} - fetch fetchSchoolShgBucketData", user.getUsername(), user.getAuthorities());
		ResponseObject response = new ResponseObject();
		try {
			ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
			String errorMsg = mpMartService.updateSHGProductList(requestMap, userProfileBean);

			if (errorMsg != null) {
				logger.error(errorMsg);
				response.setErrorMessage(errorMsg);
				// Map<String,String> responseMap= new HashMap<String, String>();
				// responseMap.put("error", errorMsg);
				return response;
			}

			Map<String, String> responseMap = new HashMap<String, String>();
			responseMap.put("ApprovedBy", userProfileBean.getUser().getName());
			responseMap.put("ApprovedDate", SUPUtil.convertDateToString(new Date()));
			responseMap.put("decision", decision);
			response.setDecision(decision);
			response.setResponseMap(responseMap);

			response.setSuccessMessage("SHG profile updated successfully.");
		} catch (Exception e) {
			response.setErrorMessage(e.getMessage());
		}

		return response;
	}

	@RequestMapping(value = "updateRequirementList", method = RequestMethod.GET)
	@ResponseBody
	public ResponseObject updateRequirementList(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		// String shgCode = SUPUtil.decryptParam(request.getParameter("shgCode"));
		String shgCode = request.getParameter("shgCode");
		String approveRemark = request.getParameter("approveRemark");

		String decision = request.getParameter("decision");

		Map<String, String> requestMap = new LinkedHashMap<String, String>();
		requestMap.put("shgCode", shgCode);
		requestMap.put("approveRemark", approveRemark);
		requestMap.put("decision", decision);

		// {shgCode
		logger.info("User - {}, Role - {} - fetch fetchSchoolShgBucketData", user.getUsername(), user.getAuthorities());
		ResponseObject response = new ResponseObject();
		try {
			ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
			String errorMsg = mpMartService.updateRequirementList(requestMap, userProfileBean);

			if (errorMsg != null) {
				logger.error(errorMsg);
				response.setErrorMessage(errorMsg);
				// Map<String,String> responseMap= new HashMap<String, String>();
				// responseMap.put("error", errorMsg);
				return response;
			}

			Map<String, String> responseMap = new HashMap<String, String>();
			responseMap.put("ApprovedBy", userProfileBean.getUser().getName());
			responseMap.put("ApprovedDate", SUPUtil.convertDateToString(new Date()));
			responseMap.put("decision", decision);
			Optional<RequirementStatus> req = requirementStatusRepository.findById(Long.parseLong(decision));
			response.setDecision(req.isPresent() ? req.get().getStatus() : null);
			response.setResponseMap(responseMap);

			response.setSuccessMessage("SHG profile updated successfully.");
		} catch (Exception e) {
			response.setErrorMessage(e.getMessage());
		}

		return response;
	}

	@GetMapping(value = "/shgProductDetails/{productIdEnc}")
	public ModelAndView shgProductDetails(@PathVariable String productIdEnc, HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("mpmart/shgProductDetails");
		String url = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
				+ request.getRequestURI(); // + "?" + request.getQueryString();
		String[] arrOfStr = url.split("/", 0);
		url = "/mpmart/index#/" + arrOfStr[5] + "/" + arrOfStr[6];
		logger.info("url : " + url);
		request.getSession().setAttribute("requestedUrl", url);
		modelAndView.addObject("user", user);
		return modelAndView;
	}

//	@GetMapping(value = "/productDetails/{id}")
//	public ModelAndView productDetails(@PathVariable String id, HttpServletRequest request, Model model) {
//		user = SUPUtil.getUserDetail();
//		Long productId = Long.parseLong(id);
//		ModelAndView modelAndView = new ModelAndView("trade/productDetails");
//		
//
//		modelAndView.addObject("productDetail", mpMartService.getSHGProductDetails(productId));
//		System.out.println("tester"+mpMartService.getSHGProductDetails(productId));
//		return modelAndView;
//	}

	@GetMapping(value = "/productDetailss/{id}")
	public ProductMappingBean productDetails(@PathVariable String id, HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		Long productId = Long.parseLong(id);
//		ModelAndView modelAndView = new ModelAndView("trade/productDetails");
//		
//
//		modelAndView.addObject("productDetail", mpMartService.getSHGProductDetails(productId));
		System.out.println("tester" + mpMartService.getSHGProductDetails(productId));
		return mpMartService.getSHGProductDetails(productId);
	}

	@RequestMapping(value = "/requirementList/{id}")
	public ModelAndView requirementList(@PathVariable String id, HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		Long productId = Long.parseLong(id);
		ModelAndView modelAndView = new ModelAndView("trade/requirementList");

		modelAndView.addObject("productRequirementProductWise", mpMartService.getRequirementDetailsProduct(productId));
		return modelAndView;

	}

	@RequestMapping(value = "fetchSRLMSHGsMemberInformationProductList", method = RequestMethod.GET)
	@ResponseBody
	public String fetchSRLMSHGsMemberInformationProductList(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - fetch SRLMSHGs Member Information", user.getUsername(),
				user.getAuthorities());
		List<ProductSHGMemberMappingBean> json = null;
		try {
			String shgGroupCode = request.getParameter("shgGroupCode");
			String productId = request.getParameter("productId");
			Long shgCode = Long.parseLong(shgGroupCode);
			Long proId = Long.parseLong(productId);
			json = mpMartService.fetchSrlmSHGMemberByShgGroupCodeProduct(shgCode, proId);
		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.error("User - {}, Role - {} - {}", user.getUsername(), user.getAuthorities(), errorMsg);
		}
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String jsonResponse = gson.toJson(json);
		return jsonResponse;
	}
//		 @RequestMapping(value = "/fetchProductDescList/{productId}", method = RequestMethod.GET)
//			@ResponseBody
//			public String fetchProductDescList( @PathVariable String productId,HttpServletRequest request) throws Exception {
//				user = SUPUtil.getUserDetail();
//				logger.info("User - {}, Role - {} - Fetching My Department User List", user.getUsername(), user.getAuthorities());
//				SRLMSHGDescriptionListJson jsonResponse = new SRLMSHGDescriptionListJson();
//
//				try {
//
//						String searchBoxVal = request.getParameter("searchBoxVal");
//						String isStitchingUniform = request.getParameter("isStitchingUniform");
//						String isApproved = request.getParameter("isApproved");
//						String district = request.getParameter("district");
//						String localbody = request.getParameter("localbody");
//						String block = request.getParameter("block");
//						int rowCounts =0;
//
//						Map<String,String> requestMap = new LinkedHashMap<String, String>();
//						requestMap.put("searchBoxVal", searchBoxVal);
//						requestMap.put("isStitchingUniform", isStitchingUniform);
//						requestMap.put("isApproved", isApproved);
//						requestMap.put("district", district);
//						requestMap.put("localbody", localbody);
//						requestMap.put("block", block);
//
//
//					    String sSortCol = request.getParameter("iSortCol_0");
//						String sSortDir = request.getParameter("sSortDir_0");
//						String sColName = request.getParameter("mDataProp_" + sSortCol);
//
//						// Fetch the page number from client
//						Integer pageNumber = 0;
//
//						// Fetch Page display length
//						Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
//
//						if (null != request.getParameter("iDisplayStart")) {
//							pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
//						}
//
//						Sort sort = null;
//						if (sColName != null) {
//							if (StringUtils.equals("asc", sSortDir)) {
//								sort = Sort.by(Direction.ASC, sColName);
//							} else {
//								sort = Sort.by(Direction.DESC, sColName);
//							}
//						} else {
//							sort = Sort.by(Direction.DESC, "id");// default sorting
//						}
//						Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
//						List<RequirementBean> bean = new ArrayList<>();
//						if(user!=null){
//							ProfileBean userProfileBean =  commonService.getLoggedInUserDetails(user,request);
//							rowCounts = mpMartService.getSRLMSHGsDescriptionListCount(pageable,userProfileBean,requestMap,productId);
//							if(rowCounts>0) {
//							   bean = mpMartService.getSRLMSHGsDescriptionList(pageable,userProfileBean,requestMap,productId);
//							}
//						}
//						jsonResponse.setiTotalDisplayRecords(rowCounts);
//						jsonResponse.setiTotalRecords(rowCounts);
//						jsonResponse.setAaData(bean);
//				}catch (Exception e) {
//					String errorMsg = e.getMessage();
//					logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
//				}
//				Gson gson = new GsonBuilder().setPrettyPrinting().create();
//				String responseJson =  gson.toJson(jsonResponse);
//				return responseJson;
//			}

	@RequestMapping(value = "/requirementListUser", method = RequestMethod.GET)
	public ModelAndView requirementListUser(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/requirementListUser");
		return modelAndView;

	}

	@RequestMapping(value = "/memberActivityList", method = RequestMethod.GET)
	public ModelAndView memberActivityList(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/memberActivityList");
		return modelAndView;

	}

	@RequestMapping(value = "/memberActivity", method = RequestMethod.GET)
	public ModelAndView memberActivity(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/memberActivity");
		return modelAndView;

	}

	@RequestMapping(value = "/memberActivityNew/{id}", method = RequestMethod.GET)
	public ModelAndView memberActivityNew(@PathVariable String id, HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying shgProductMapping  page ", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/memberActivityNew");
		return modelAndView;

	}

	@RequestMapping(value = "/fetchProductReqListUser", method = RequestMethod.GET)
	@ResponseBody
	public String fetchProductReqListUser(HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Fetching My Department User List", user.getUsername(),
				user.getAuthorities());
		SRLMSHGDescriptionListJson jsonResponse = new SRLMSHGDescriptionListJson();

		try {

			String searchBoxVal = request.getParameter("searchBoxVal");
			String isStitchingUniform = request.getParameter("isStitchingUniform");
			String isApproved = request.getParameter("isApproved");
			String district = request.getParameter("district");
			String localbody = request.getParameter("localbody");
			String block = request.getParameter("block");
			String status = request.getParameter("status");
			int rowCounts = 0;

			Map<String, String> requestMap = new LinkedHashMap<String, String>();
			requestMap.put("searchBoxVal", searchBoxVal);
			requestMap.put("isStitchingUniform", isStitchingUniform);
			requestMap.put("isApproved", isApproved);
			requestMap.put("district", district);
			requestMap.put("localbody", localbody);
			requestMap.put("block", block);
			requestMap.put("status", status);

			String sSortCol = request.getParameter("iSortCol_0");
			String sSortDir = request.getParameter("sSortDir_0");
			String sColName = request.getParameter("mDataProp_" + sSortCol);

			// Fetch the page number from client
			Integer pageNumber = 0;

			// Fetch Page display length
			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));

			if (null != request.getParameter("iDisplayStart")) {
				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
			}

			Sort sort = null;
			if (sColName != null) {
				if (StringUtils.equals("asc", sSortDir)) {
					sort = Sort.by(Direction.ASC, sColName);
				} else {
					sort = Sort.by(Direction.DESC, sColName);
				}
			} else {
				sort = Sort.by(Direction.DESC, "id");// default sorting
			}
			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
			List<RequirementBean> bean = new ArrayList<>();
			if (user != null) {
				ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
				rowCounts = mpMartService.getSRLMSHGsProdReqListCount(pageable, userProfileBean, requestMap);
				if (rowCounts > 0) {
					bean = mpMartService.getSRLMSHGsProdReqList(pageable, userProfileBean, requestMap);
				}
			}
			jsonResponse.setiTotalDisplayRecords(rowCounts);
			jsonResponse.setiTotalRecords(rowCounts);
			jsonResponse.setAaData(bean);
		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
		}
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String responseJson = gson.toJson(jsonResponse);
		return responseJson;
	}

	/*************** Fetch Pending Ordres Aajivika Mart **************/

	@RequestMapping(value = "/fetchPendingReqListUser", method = RequestMethod.GET)
	@ResponseBody
	public String fetchPendingReqListUser(HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Fetching My Department User List", user.getUsername(),
				user.getAuthorities());
		SRLMSHGDescriptionListJson jsonResponse = new SRLMSHGDescriptionListJson();

		try {

			String searchBoxVal = request.getParameter("searchBoxVal");
			String isStitchingUniform = request.getParameter("isStitchingUniform");
			String isApproved = request.getParameter("isApproved");
			String district = request.getParameter("district");
			String localbody = request.getParameter("localbody");
			String block = request.getParameter("block");
			String status = request.getParameter("status");
			int rowCounts = 0;

			Map<String, String> requestMap = new LinkedHashMap<String, String>();
			requestMap.put("searchBoxVal", searchBoxVal);
			requestMap.put("isStitchingUniform", isStitchingUniform);
			requestMap.put("isApproved", isApproved);
			requestMap.put("district", district);
			requestMap.put("localbody", localbody);
			requestMap.put("block", block);
			requestMap.put("status", status);

			String sSortCol = request.getParameter("iSortCol_0");
			String sSortDir = request.getParameter("sSortDir_0");
			String sColName = request.getParameter("mDataProp_" + sSortCol);

			// Fetch the page number from client
			Integer pageNumber = 0;

			// Fetch Page display length
			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));

			if (null != request.getParameter("iDisplayStart")) {
				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
			}

			Sort sort = null;
			if (sColName != null) {
				if (StringUtils.equals("asc", sSortDir)) {
					sort = Sort.by(Direction.ASC, sColName);
				} else {
					sort = Sort.by(Direction.DESC, sColName);
				}
			} else {
				sort = Sort.by(Direction.DESC, "id");// default sorting
			}
			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
			List<RequirementBean> bean = new ArrayList<>();
			if (user != null) {
				ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
				rowCounts = mpMartService.getSRLMSHGsPendingReqListCount(pageable, userProfileBean, requestMap);
				if (rowCounts > 0) {
					bean = mpMartService.getSRLMSHGsPendingReqList(pageable, userProfileBean, requestMap);
				}
			}
			jsonResponse.setiTotalDisplayRecords(rowCounts);
			jsonResponse.setiTotalRecords(rowCounts);
			jsonResponse.setAaData(bean);
		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
		}
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String responseJson = gson.toJson(jsonResponse);
		return responseJson;
	}

	@RequestMapping(value = "/addMemberActivity", method = RequestMethod.POST)

	public ResponseObject addMemberActivity(ShgSrlmMemberActivityBean memberActivityBean,
			HttpServletRequest httpServletRequest) throws Exception {

		logger.info("Inside  submitProductMapping method");
		user = SUPUtil.getUserDetail();
		ResponseObject response = new ResponseObject();
		try {

			String errorMsg = productMasterService.submitSHGMemberActivity(memberActivityBean);

			if (errorMsg != null) {
				logger.error(errorMsg);
				response.setErrorMessage(errorMsg);
				return response;
			}
			response.setSuccessMessage("Activity Added Successfully.");
		} catch (Exception e) {
			response.setErrorMessage(e.getMessage());
		}

		return response;
	}

	@RequestMapping(value = "/viewMemberActivity/{id}/{memberName}", method = RequestMethod.GET)
	public ModelAndView viewMemberActivity(@PathVariable String id, @PathVariable String memberName,
			HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());

		ModelAndView modelAndView = new ModelAndView("trade/viewMemberActivity");
		modelAndView.addObject("memberName", memberName);
		modelAndView.addObject("id", id);
		return modelAndView;
	}

	@RequestMapping(value = "viewMemberAllActivity/{memberCode}", method = RequestMethod.GET)
	public List<ShgSrlmMemberActivityBean> viewMemberAllActivity(@PathVariable String memberCode,
			HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		// String memcode = SUPUtil.decryptParam(memberCode);
		List<ShgSrlmMemberActivityBean> bean = null;

		try {
			if (user != null) {

				bean = productMasterService.getViewMemberActivity(memberCode);

//
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return bean;
	}

	@GetMapping(value = "fetchActivityCategories")
	public List<ActivityCategoryBean> fetchActivityCategories(HttpServletRequest request) {
		// logger.info("Request received for state query");
		return commonService.fetchActivityCategories();
	}

	@RequestMapping(value = "fetchActivitySubCategories/{categoryId}", method = RequestMethod.GET)
	@ResponseBody
	public List<ActivitySubCategorybean> fetchActivitySubCategories(@PathVariable Long categoryId,
			HttpServletRequest request) {
		return commonService.fetchSubCategoryByCategory(categoryId);
	}

	@RequestMapping(value = "fetchActivityBySubCategories/{subCategoryId}", method = RequestMethod.GET)
	@ResponseBody
	public List<ActivityListBean> fetchActivityBySubCategories(@PathVariable Long subCategoryId,
			HttpServletRequest request) {
		return commonService.fetchActivityBySubCategory(subCategoryId);
	}

	@RequestMapping(value = "/deleteUser", method = RequestMethod.GET)
	@ResponseBody
	public ResponseObject deleteUser(HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Deleting User", user.getUsername(), user.getAuthorities());
		String activityId = request.getParameter("activityId");
		String memberCode = request.getParameter("memberCode");
		ResponseObject response = new ResponseObject();

		String errorMsg = mpMartService.deleteUser(Long.parseLong(activityId), Long.parseLong(memberCode));

		if (errorMsg != null) {
			response.setErrorMessage(errorMsg);
			logger.error("User - {}, Role - {} - {}", user.getUsername(), user.getAuthorities(), errorMsg);
		} else {
			response.setSuccessMessage("User deleted successfully!");
			logger.info("User - {}, Role - {} - User deleted successfully!", user.getUsername(), user.getAuthorities());
		}
		return response;
	}

	@RequestMapping(value = "/addPreviousIncome", method = RequestMethod.POST)

	public ResponseObject addPreviousIncome(SrlmSHGMemberBean bean, HttpServletRequest httpServletRequest)
			throws Exception {

		logger.info("Inside  submitProductMapping method");
		user = SUPUtil.getUserDetail();
		ResponseObject response = new ResponseObject();
		try {

			String errorMsg = mpMartService.addPreviousMemberIncome(bean);

			if (errorMsg != null) {
				logger.error(errorMsg);
				response.setErrorMessage(errorMsg);
				return response;
			}
			response.setSuccessMessage("Income Added Successfully.");
		} catch (Exception e) {
			response.setErrorMessage(e.getMessage());
		}

		return response;
	}

	@RequestMapping(value = "/manageCategory", method = RequestMethod.GET)
	public ModelAndView manageCategory(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/manageCategory");
		return modelAndView;
	}

	@GetMapping(value = "/fetchcategoryList", produces = "application/json;charset=UTF-8")
	public String fetchUserList(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		String searchBoxVal = request.getParameter("searchBoxVal");
		String status = request.getParameter("status");
		String parentId = request.getParameter("parentId");
		String sSortCol = request.getParameter("iSortCol_0");
		String sSortDir = request.getParameter("sSortDir_0");
		String sColName = request.getParameter("mDataProp_" + sSortCol);
		Integer pageNumber = 0;
		Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
		if (null != request.getParameter("iDisplayStart")) {
			pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
		}
		Sort sort = null;
		if (sColName != null) {
			if (StringUtils.equals("asc", sSortDir)) {
				sort = Sort.by(Direction.ASC, sColName);
			} else {
				sort = Sort.by(Direction.DESC, sColName);
			}
		} else {
			sort = Sort.by(Direction.DESC, "modifiedDate");// default sorting
		}
		Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
		ListBean listBean = categoryService.getAllCategories(pageable, searchBoxVal, parentId);
		return new Gson().toJson(listBean);
	}

	@RequestMapping(value = "/addCategory", method = RequestMethod.GET)
	public ModelAndView addCategory(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/addCategoryForm");
		return modelAndView;
	}

	@GetMapping(value = "fetchParentCategories")
	public List<CategoryBean> fetchParentCategories(HttpServletRequest request) {
		return categoryService.fetchParentCategories();
	}

	@GetMapping(value = "fetchParentActivityCategories")
	public List<ActivityCategoryBean> fetchParentActivityCategories(HttpServletRequest request) {
		return categoryService.fetchParentActivityCategories();
	}

	@RequestMapping(value = "/editCategoryForm/{id}", method = RequestMethod.GET)
	public ModelAndView editCategoryForm(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/editCategoryForm");
		return modelAndView;
	}

	@RequestMapping(value = "/saveCategory", method = RequestMethod.POST)
	public ResponseObject saveCategory(CategoryBean assetBean, HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = categoryService.addCategory(request, assetBean);
		if (response != null) {
			response.setSuccessMessage("Category saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in save category!");
		}
		return response;
	}

	@RequestMapping(value = "fetchCategory/{id}", method = RequestMethod.GET)
	public CategoryBean fetchCategory(@PathVariable String id, HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		String categoryId = SUPUtil.decryptParam(id);
		CategoryBean bean = null;

		try {
			if (user != null) {

				bean = categoryService.getCategory(categoryId);
//
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return bean;
	}

	@RequestMapping(value = "/editCategory", method = RequestMethod.POST)
	public ResponseObject editCategory(CategoryBean assetBean, HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = categoryService.editCategory(request, assetBean);
		if (response != null) {
			response.setSuccessMessage("Category saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in save category!");
		}
		return response;
	}

	@RequestMapping(value = "/manageProduct", method = RequestMethod.GET)
	public ModelAndView manageProduct(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/manageProduct");
		return modelAndView;
	}

	@GetMapping(value = "/fetchProductListShow", produces = "application/json;charset=UTF-8")
	public String fetchProductListShow(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		String searchBoxVal = request.getParameter("searchBoxVal");
		String status = request.getParameter("status");
		String parentId = request.getParameter("emailId");
		String sSortCol = request.getParameter("iSortCol_0");
		String sSortDir = request.getParameter("sSortDir_0");
		String sColName = request.getParameter("mDataProp_" + sSortCol);
		Integer pageNumber = 0;
		Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
		if (null != request.getParameter("iDisplayStart")) {
			pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
		}
		Sort sort = null;
		if (sColName != null) {
			if (StringUtils.equals("asc", sSortDir)) {
				sort = Sort.by(Direction.ASC, sColName);
			} else {
				sort = Sort.by(Direction.DESC, sColName);
			}
		} else {
			sort = Sort.by(Direction.DESC, "modifiedDate");// default sorting
		}
		Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
		ListBean listBean = productMasterService.getAllProducts(pageable, searchBoxVal, status);
		return new Gson().toJson(listBean);
	}

	@RequestMapping(value = "/addProduct", method = RequestMethod.GET)
	public ModelAndView addProduct(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/addProductForm");
		return modelAndView;
	}

	@RequestMapping(value = "/saveProduct", method = RequestMethod.POST)
	public ResponseObject saveProduct(@RequestBody ProductMasterBean prodBean, HttpServletRequest request)
			throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = productMasterService.addProduct(request, prodBean);
		if (response != null) {
			response.setSuccessMessage("Product saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in save Product!");
		}
		return response;
	}

	@RequestMapping(value = "/editProductForm/{id}", method = RequestMethod.GET)
	public ModelAndView editProductForm(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/editProductForm");
		return modelAndView;
	}

	@RequestMapping(value = "fetchProduct/{id}", method = RequestMethod.GET)
	public ProductMasterBean fetchProduct(@PathVariable String id, HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		String productId = SUPUtil.decryptParam(id);
		ProductMasterBean bean = null;

		try {
			if (user != null) {

				bean = productMasterService.getProduct(productId);
//
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return bean;
	}

	@RequestMapping(value = "/editProduct", method = RequestMethod.POST)
	public ResponseObject editProduct(@RequestBody ProductMasterBean productBean, HttpServletRequest request)
			throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = productMasterService.editProduct(request, productBean);
		if (response != null) {
			response.setSuccessMessage("Category saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in save category!");
		}
		return response;
	}

	@RequestMapping(value = "/editProductMappingDetails/{id}", method = RequestMethod.GET)
	public ModelAndView editProductMappingDetails(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		String productId = SUPUtil.decryptParam(id);
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/editProductMappingDetails");
		return modelAndView;
	}

	/*
	 * @RequestMapping(value = "fetchProductMappingList/{id}", method =
	 * RequestMethod.GET) public ProductMappingBean fetchProductMappingList(
	 *
	 * @PathVariable String id, HttpServletRequest request) {
	 *
	 * user = SUPUtil.getUserDetail(); String productId = SUPUtil.decryptParam(id);
	 * ProductMappingBean bean =null;
	 *
	 * try { if(user!=null) { bean =
	 * mpMartService.getSHGProductDetails(Long.parseLong(productId)); } }catch
	 * (Exception e) { // TODO: handle exception } return bean; }
	 */
	@RequestMapping(value = "fetchProductMappingListForEdit/{id}", method = RequestMethod.GET)
	public ProductMappingBean fetchProductMappingList(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		String productId = SUPUtil.decryptParam(id);
		ProductMappingBean bean = null;
		try {
			if (user != null) {
				bean = mpMartService.getSHGProductDetailsForEdit(productId);
			}
		} catch (Exception e) {
		}
		return bean;
	}

	@RequestMapping(value = "/submitEditProductMapping", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseObject submitEditProductMapping(ProductMappingBean productMappingBean,
			HttpServletRequest httpServletRequest) throws Exception {

		System.out.println("Inside  submitProductMapping method");
		logger.info("Inside  submitProductMapping method");
		user = SUPUtil.getUserDetail();
		ResponseObject response = new ResponseObject();
		try {

			String errorMsg = productMasterService.submitEditSHGProductMapping(productMappingBean);

			if (errorMsg != null) {
				logger.error(errorMsg);
				response.setErrorMessage(errorMsg);
				return response;
			}
			response.setSuccessMessage("Product Edited  Successfully.");
		} catch (Exception e) {
			response.setErrorMessage(e.getMessage());
		}

		return response;
	}

	@RequestMapping(value = "initListProductMapEdit", method = RequestMethod.GET)
	public ProductMappingBean initListProductMapEdit(HttpServletRequest request) {

		ProductMappingBean bean = new ProductMappingBean();
		List<ProductSupplierAttribute> personDetailsList = new ArrayList<ProductSupplierAttribute>();
		ProductSupplierAttribute ptRegPrsnDtlbean = new ProductSupplierAttribute();
		ptRegPrsnDtlbean.setId(null);
		// ptRegPrsnDtlbean.setAnnualGrossTurnOver(Long.valueOf("0"));
		ptRegPrsnDtlbean.setAttributeName(null);
		ptRegPrsnDtlbean.setAttributeValue(null);

		personDetailsList.add(ptRegPrsnDtlbean);
		bean.setProductSupplierAttributeEdit(personDetailsList);

		return bean;
	}

	@RequestMapping(value = "/buyersList", method = RequestMethod.GET)
	public ModelAndView buyersList(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/buyersList");
		return modelAndView;
	}

	@GetMapping("/fetchBuyersList")
	@ResponseBody // to return json object
	public Map<String, Object> getAllCustomer(@RequestParam(defaultValue = "") String searchBoxVal, // for searching
			@RequestParam(defaultValue = "0") int iDisplayStart,
			@RequestParam(defaultValue = "10") int iDisplayLength) {

		Page<Customer> customers = customerService.getCustomers(searchBoxVal, iDisplayStart, iDisplayLength);


		Map<String, Object> response = new HashMap<>();
		response.put("data", customers.getContent());
		response.put("totalRecords", customers.getTotalElements());
		response.put("recordsFiltered", customers.getTotalElements());

		return response;
	}

//	@RequestMapping(value = "/fetchBuyersList", method = RequestMethod.GET)
//	@ResponseBody
//	public String fetchBuyersList(HttpServletRequest request) throws Exception {
//		user = SUPUtil.getUserDetail();
//		logger.info("User - {}, Role - {} - Fetching My Department User List", user.getUsername(),
//				user.getAuthorities());
//		CustomerListJson jsonResponse = new CustomerListJson();
//
//		try {
//
//			String searchBoxVal = request.getParameter("searchBoxVal");
//			String isStitchingUniform = request.getParameter("isStitchingUniform");
//			String isApproved = request.getParameter("isApproved");
//			String district = request.getParameter("district");
//			String localbody = request.getParameter("localbody");
//			String block = request.getParameter("block");
//			int rowCounts = 0;
//
//			Map<String, String> requestMap = new LinkedHashMap<String, String>();
//			requestMap.put("searchBoxVal", searchBoxVal);
//			requestMap.put("isStitchingUniform", isStitchingUniform);
//			requestMap.put("isApproved", isApproved);
//			requestMap.put("district", district);
//			requestMap.put("localbody", localbody);
//			requestMap.put("block", block);
//
//			String sSortCol = request.getParameter("iSortCol_0");
//			String sSortDir = request.getParameter("sSortDir_0");
//			String sColName = request.getParameter("mDataProp_" + sSortCol);
//
//			// Fetch the page number from client
//			Integer pageNumber = 0;
//
//			// Fetch Page display length
//			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
//
//			if (null != request.getParameter("iDisplayStart")) {
//				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
//			}
//
//			Sort sort = null;
//			if (sColName != null) {
//				if (StringUtils.equals("asc", sSortDir)) {
//					sort = Sort.by(Direction.ASC, sColName);
//				} else {
//					sort = Sort.by(Direction.DESC, sColName);
//				}
//			} else {
//				sort = Sort.by(Direction.DESC, "id");// default sorting
//			}
//			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
//			List<CustomerBean> bean = new ArrayList<>();
//			if (user != null) {
//				ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
//				rowCounts = customerService.getCustomerListCount(pageable, userProfileBean, requestMap);
//				if (rowCounts > 0) {
//					bean = customerService.getCustomerList(pageable, userProfileBean, requestMap);
//				}
//			}
//			jsonResponse.setiTotalDisplayRecords(rowCounts);
//			jsonResponse.setiTotalRecords(rowCounts);
//			jsonResponse.setAaData(bean);
//		} catch (Exception e) {
//			String errorMsg = e.getMessage();
//			logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
//		}
//		Gson gson = new GsonBuilder().setPrettyPrinting().create();
//		String responseJson = gson.toJson(jsonResponse);
//		return responseJson;
//	}

	@RequestMapping(value = "/activityCategory", method = RequestMethod.GET)
	public ModelAndView activityCategory(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/manageActivityCategory");
		return modelAndView;
	}

	@GetMapping(value = "/fetchActivityCategoryList", produces = "application/json;charset=UTF-8")
	public String fetchActivityCategoryList(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		String searchBoxVal = request.getParameter("searchBoxVal");
		String status = request.getParameter("status");
		String name = request.getParameter("name");
		String parentId = request.getParameter("emailId");
		String sSortCol = request.getParameter("iSortCol_0");
		String sSortDir = request.getParameter("sSortDir_0");
		String sColName = request.getParameter("mDataProp_" + sSortCol);
		Integer pageNumber = 0;
		Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
		if (null != request.getParameter("iDisplayStart")) {
			pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
		}
		Sort sort = null;
		if (sColName != null) {
			if (StringUtils.equals("asc", sSortDir)) {
				sort = Sort.by(Direction.ASC, sColName);
			} else {
				sort = Sort.by(Direction.DESC, sColName);
			}
		} else {
			sort = Sort.by(Direction.DESC, "modifiedDate");// default sorting
		}
		Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
		ListBean listBean = categoryService.getAllActivityCategories(pageable, searchBoxVal, status, 0L);
		return new Gson().toJson(listBean);
	}

	@RequestMapping(value = "/addActivityCategory", method = RequestMethod.GET)
	public ModelAndView addActivityCategory(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/addActivityCategoryForm");
		return modelAndView;
	}

	@RequestMapping(value = "/saveActivityCategory", method = RequestMethod.POST)
	public ResponseObject saveActivityCategory(ActivityCategoryBean assetBean, HttpServletRequest request)
			throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = categoryService.addActivityCategory(request, assetBean);
		if (response != null) {
			response.setSuccessMessage("Category saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in save category!");
		}
		return response;
	}

	@RequestMapping(value = "/editActivityCategoryForm/{id}", method = RequestMethod.GET)
	public ModelAndView editActivityCategoryForm(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/editActivityCategoryForm");
		return modelAndView;
	}

	@RequestMapping(value = "fetchActivityCategory/{id}", method = RequestMethod.GET)
	public ActivityCategoryBean fetchActivityCategory(@PathVariable String id, HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		String categoryId = SUPUtil.decryptParam(id);
		ActivityCategoryBean bean = null;

		try {
			if (user != null) {

				bean = categoryService.getActivityCategory(categoryId);
//
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return bean;
	}

	@RequestMapping(value = "/manageActivity", method = RequestMethod.GET)
	public ModelAndView manageActivity(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/manageActivity");
		return modelAndView;
	}

	@GetMapping(value = "/fetchActivityListShow", produces = "application/json;charset=UTF-8")
	public String fetchActivityListShow(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		String searchBoxVal = request.getParameter("searchBoxVal");
		String status = request.getParameter("status");
		String parentId = request.getParameter("emailId");
		String sSortCol = request.getParameter("iSortCol_0");
		String sSortDir = request.getParameter("sSortDir_0");
		String sColName = request.getParameter("mDataProp_" + sSortCol);
		Integer pageNumber = 0;
		Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));
		if (null != request.getParameter("iDisplayStart")) {
			pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
		}
		Sort sort = null;
		if (sColName != null) {
			if (StringUtils.equals("asc", sSortDir)) {
				sort = Sort.by(Direction.ASC, sColName);
			} else {
				sort = Sort.by(Direction.DESC, sColName);
			}
		} else {
			sort = Sort.by(Direction.DESC, "modifiedDate");// default sorting
		}
		Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
		ListBean listBean = mpMartService.getAllActivities(pageable, searchBoxVal, status);
		return new Gson().toJson(listBean);
	}

	@RequestMapping(value = "/addActivity", method = RequestMethod.GET)
	public ModelAndView addActivity(HttpServletRequest request, Model model) {
		user = SUPUtil.getUserDetail();
		ModelAndView modelAndView = new ModelAndView("trade/addActivityForm");
		return modelAndView;
	}

	@RequestMapping(value = "/saveActivity", method = RequestMethod.POST)
	public ResponseObject saveActivity(ActivityListBean prodBean, HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = mpMartService.addActivity(request, prodBean);
		if (response != null) {
			response.setSuccessMessage("Activity saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in saving Activity!");
		}
		return response;
	}

	@RequestMapping(value = "/editActivityForm/{id}", method = RequestMethod.GET)
	public ModelAndView editActivityForm(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/editActivityForm");
		return modelAndView;
	}

	@RequestMapping(value = "fetchActivity/{id}", method = RequestMethod.GET)
	public ActivityListBean fetchActivity(@PathVariable String id, HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		String productId = SUPUtil.decryptParam(id);
		ActivityListBean bean = null;
		try {
			// if (user != null) {
//FIXME Check why user is null

			bean = mpMartService.getActivity(productId);
			// }
		} catch (Exception e) {
			// TODO: handle exception
		}
		return bean;
	}

	@RequestMapping(value = "/editActivity", method = RequestMethod.POST)
	public ResponseObject editActivity(ActivityListBean productBean, HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = mpMartService.editActivity(request, productBean);
		if (response != null) {
			response.setSuccessMessage("Category saved successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in save category!");
		}
		return response;
	}

	@RequestMapping(value = "/addNewActivity/{id}", method = RequestMethod.GET)
	public ModelAndView addNewActivity(@PathVariable String id, HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying edit page", user.getUsername(), user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/addNewActivity");
		return modelAndView;
	}

	@RequestMapping(value = "fetchActivityData/{id}", method = RequestMethod.GET)
	public ProductSHGMemberMappingBean fetchActivityData(@PathVariable String id, HttpServletRequest request) {

		user = SUPUtil.getUserDetail();
		// String productId = SUPUtil.decryptParam(id);
		ProductSHGMemberMappingBean bean = new ProductSHGMemberMappingBean();

		try {
			SrlmShgMember entity = srlmShgMemberRepository.findByShgMemberCode(id);
			if (entity != null) {
				bean.setMemberId(Long.parseLong(entity.getShgMemberCode()));
				bean.setMemberName(entity.getMemberName());
				bean.setShgGroupCode(Long.parseLong(entity.getShgGroupCode()));
				// bean = mpMartService.getActivity(productId);
//
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return bean;
	}

	@RequestMapping(value = "/fetchMemberActivityList", method = RequestMethod.GET)
	@ResponseBody
	public String fetchMemberActivityList(HttpServletRequest request) throws Exception {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Fetching My Department User List", user.getUsername(),
				user.getAuthorities());
		MemberActivityListJson jsonResponse = new MemberActivityListJson();

		try {

			String searchBoxVal = request.getParameter("searchBoxVal");
			String isStitchingUniform = request.getParameter("isStitchingUniform");
			String isApproved = request.getParameter("isApproved");
			String district = request.getParameter("district");
			String localbody = request.getParameter("localbody");
			String block = request.getParameter("block");
			int rowCounts = 0;

			Map<String, String> requestMap = new LinkedHashMap<String, String>();
			requestMap.put("searchBoxVal", searchBoxVal);
			requestMap.put("isStitchingUniform", isStitchingUniform);
			requestMap.put("isApproved", isApproved);
			requestMap.put("district", district);
			requestMap.put("localbody", localbody);
			requestMap.put("block", block);

			String sSortCol = request.getParameter("iSortCol_0");
			String sSortDir = request.getParameter("sSortDir_0");
			String sColName = request.getParameter("mDataProp_" + sSortCol);

			// Fetch the page number from client
			Integer pageNumber = 0;

			// Fetch Page display length
			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));

			if (null != request.getParameter("iDisplayStart")) {
				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
			}

			Sort sort = null;
			if (sColName != null) {
				if (StringUtils.equals("asc", sSortDir)) {
					sort = Sort.by(Direction.ASC, sColName);
				} else {
					sort = Sort.by(Direction.DESC, sColName);
				}
			} else {
				sort = Sort.by(Direction.DESC, "id");// default sorting
			}
			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
			List<ShgSrlmMemberActivityBean> bean = new ArrayList<>();
			if (user != null) {
				ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
				rowCounts = mpMartService.getSrlmMemberActivityListCount(pageable, userProfileBean, requestMap);
				if (rowCounts > 0) {
					bean = mpMartService.getSrlmMemberActivityList(pageable, userProfileBean, requestMap);
				}
			}
			jsonResponse.setiTotalDisplayRecords(rowCounts);
			jsonResponse.setiTotalRecords(rowCounts);
			jsonResponse.setAaData(bean);
		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
		}
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String responseJson = gson.toJson(jsonResponse);
		return responseJson;
	}

	@GetMapping(value = "fetchRequirementStatus")
	public List<RequirementStatusBean> fetchRequirementStatus(HttpServletRequest request) {
		return categoryService.fetchRequirementStatus();
	}

	@RequestMapping(value = "/MpMartMis1", method = RequestMethod.GET)
	public ModelAndView MpMartMis1(HttpServletRequest request) {
		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Displaying view MpMartMis1 Page", user.getUsername(),
				user.getAuthorities());
		ModelAndView modelAndView = new ModelAndView("trade/MpMartMis1");
		return modelAndView;
	}

	@RequestMapping(value = "/fetchMpMartMis1", method = RequestMethod.GET)
	@ResponseBody
	public String fetchMpMartMis1(HttpServletRequest request) throws Exception {

		user = SUPUtil.getUserDetail();
		logger.info("User - {}, Role - {} - Fetching Fetch Payment File Detail ", user.getUsername(),
				user.getAuthorities());
		ResponseDataTableJson json = new ResponseDataTableJson();

		try {
			String searchBoxVal = request.getParameter("searchBoxVal");
			String status = request.getParameter("status");
			String district = request.getParameter("district");
			String localbody = request.getParameter("localbody");
			String block = request.getParameter("block");
			String educationBlock = request.getParameter("educationblock");
			String sessionId = request.getParameter("sessionId");

			Map<String, String> requestMap = new LinkedHashMap<String, String>();
			requestMap.put("searchBoxVal", searchBoxVal);
			requestMap.put("status", status);
			requestMap.put("district", district);
			requestMap.put("localbody", localbody);
			requestMap.put("block", block);
			requestMap.put("educationBlock", educationBlock);
			requestMap.put("sessionId", sessionId);

			String sSortCol = request.getParameter("iSortCol_0");
			String sSortDir = request.getParameter("sSortDir_0");
			String sColName = request.getParameter("mDataProp_" + sSortCol);

			// Fetch the page number from client
			Integer pageNumber = 0;

			// Fetch Page display length
			Integer pageDisplayLength = Integer.valueOf(request.getParameter("iDisplayLength"));

			if (null != request.getParameter("iDisplayStart")) {
				pageNumber = (Integer.valueOf(request.getParameter("iDisplayStart")) / pageDisplayLength);
			}

			Sort sort = null;
			if (sColName != null) {
				if (StringUtils.equals("asc", sSortDir)) {
					sort = Sort.by(Direction.ASC, sColName);
				} else {
					sort = Sort.by(Direction.DESC, sColName);
				}
			} else {
				sort = Sort.by(Direction.DESC, "id");// default sorting
			}

			Pageable pageable = PageRequest.of(pageNumber, pageDisplayLength, sort);
			if (user != null) {
				ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
				json = mpMartService.getMpMartMis1(pageable, userProfileBean, requestMap);
			}

		} catch (Exception e) {
			String errorMsg = e.getMessage();
			logger.error("User - " + user.getUsername() + ", Role - " + user.getAuthorities() + " - " + errorMsg);
		}
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		String jsonResponse = gson.toJson(json);
		return jsonResponse;
	}

	// update ActivityCategory

	@RequestMapping(value = "/updateActivityCategory", method = RequestMethod.POST)
	public ResponseObject updateActivityCategory(ActivityCategoryBean assetBean, HttpServletRequest request)
			throws Exception {
		user = SUPUtil.getUserDetail();
		ResponseObject response = null;
		response = categoryService.updateActivityCategory(request, assetBean);
		if (response != null) {
			response.setSuccessMessage("Category Updated successfully!");
		} else {
			response = new ResponseObject();
			response.setSuccessMessage("Error in update category!");
		}
		return response;
	}

	// PinCode API
	
	 @GetMapping("/pincode/{pin}")
	    public PincodeLookupResponse lookup(@PathVariable("pin") Long pin) {
	        return pincodeDbLookupService.fetchPinCode(pin);
	    }
	 
	 @GetMapping("/wheelsPincode/{pin}")
	 public PincodeLookupResponse lookupForWheels(@PathVariable("pin") Long pin) {
	     return pincodeDbLookupService.fetchPinCodeForWheels(pin);
	 }
	 
	// ================= SERVICE PROVIDER LIST =================

	 @RequestMapping(
	         value = "/fetchServiceProviderList",
	         method = RequestMethod.GET,
	         produces = MediaType.APPLICATION_JSON_VALUE)
	 @ResponseBody
	 public String fetchServiceProviderList(
	         HttpServletRequest request) throws Exception {

	     user = SUPUtil.getUserDetail();
	     ProfileBean userProfileBean =
	    	        commonService.getLoggedInUserDetails(user, request);
	     
	     ServiceProviderListJson jsonResponse =
	             new ServiceProviderListJson();

	     try {

	         String searchBoxVal =
	                 request.getParameter("searchBoxVal");

	         // ================= PAGINATION =================

	         Integer pageNumber = 0;

	         Integer pageDisplayLength =
	                 Integer.valueOf(
	                         request.getParameter("iDisplayLength"));

	         if (request.getParameter("iDisplayStart") != null) {

	             pageNumber =
	                     Integer.valueOf(
	                             request.getParameter("iDisplayStart"))
	                             / pageDisplayLength;
	         }

	         Pageable pageable =
	                 PageRequest.of(pageNumber, pageDisplayLength);

	         List<ServiceProviderDTO> list =
	                 new ArrayList<>();

	         int rowCount = 0;

	         rowCount = mpMartService.getServiceProviderCount(
	        	        searchBoxVal,
	        	        userProfileBean);

	        	if (rowCount > 0) {

	        	    list = mpMartService.getServiceProviderList(
	        	            pageable,
	        	            searchBoxVal,
	        	            userProfileBean);
	        	}

	         jsonResponse.setiTotalRecords(rowCount);

	         jsonResponse.setiTotalDisplayRecords(rowCount);

	         jsonResponse.setAaData(list);

	     } catch (Exception e) {

	         e.printStackTrace();
	     }

	     return new Gson().toJson(jsonResponse);
	 }
	 @PostMapping("/updateServiceProviderApproval")
	 public ResponseObject updateServiceProviderApproval(
	         @RequestBody ApprovalRequestDto req) {

	     return mpMartService.updateServiceProviderApproval(req);
	 }
	 
	 
	 
	 @GetMapping("/fetchApprovedServices")
	 public Map<String, Object> fetchApprovedServices(
	         @RequestParam(defaultValue = "") String searchBoxVal,
	         @RequestParam(defaultValue = "0") Integer iDisplayStart,
	         @RequestParam(defaultValue = "10") Integer iDisplayLength,
	         HttpServletRequest request) {
		 
		 ProfileBean userProfileBean =
			        commonService.getLoggedInUserDetails(user, request);

		 return mpMartService.fetchApprovedServices(
			        searchBoxVal,
			        iDisplayStart,
			        iDisplayLength,
			        userProfileBean);
	 }
	 @PostMapping("/updateServiceApproval")
	 public ResponseEntity<?> updateServiceApproval(
	         @RequestBody ServiceApprovalRequestDTO request) {

	     try {

	    	 mpMartService
	                 .updateServiceApproval(request);

	         return ResponseEntity.ok(
	                 Map.of(
	                         "status", true,
	                         "message",
	                         "Service status updated successfully"));

	     } catch (Exception e) {

	         return ResponseEntity.badRequest().body(
	                 Map.of(
	                         "status", false,
	                         "message", e.getMessage()));
	     }
	 }
	 
	 
	 // when a district want to start wheels system 
	 @PostMapping("/districtServiceRequest")
	 public ResponseEntity<?> requestService(HttpServletRequest request) {

		 user = SUPUtil.getUserDetail();
		    logger.info("User - {}, Role - {} - Displaying viewSHG page", user.getUsername(), user.getAuthorities());
		   // System.out.println("hh user -->"+ user);
			
	     ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
	     		

	     return ResponseEntity.ok(
	    		 mpMartService.saveDistrictServiceRequest(userProfileBean)
	     );
	 }
	 
	 
	 @GetMapping("/districtServiceRequest/myRequest")
	    public ResponseObject getMyRequest(HttpServletRequest request) {

	        user = SUPUtil.getUserDetail();
	        logger.info("User - {} - Fetching active district service request", user.getUsername());

	        ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);

	        return mpMartService.getMyRequest(userProfileBean);
	    }
	 
	 //admin
	 @GetMapping("/districtServiceRequest/list")
	 public ResponseEntity<DistrictServiceRequestListDto> fetchDistrictServiceRequests(
	         HttpServletRequest request) {

	     return mpMartService.fetchDistrictServiceRequests(request);
	 }
	 
	 	//admin
		 @PutMapping("/districtServiceRequest/approve")
		 public ResponseObject approveRequest(
		         @RequestParam Long requestId,
		         HttpServletRequest request) {

			 user = SUPUtil.getUserDetail();
				if (user != null)
					logger.info("User - {}, Role - {} - Fetching ", user.getUsername(),
							user.getAuthorities());
				
		     ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);

		     return mpMartService
		             .approveDistrictServiceRequest(requestId, userProfileBean);
		 }
		 
}
