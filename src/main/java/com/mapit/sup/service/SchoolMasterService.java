package com.mapit.sup.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;

import com.mapit.sup.bean.ProfileBean;
import com.mapit.sup.bean.SchoolClassDetailsBean;
import com.mapit.sup.bean.SchoolClassSizeDetailsBean;
import com.mapit.sup.bean.SchoolMasterBean;
import com.mapit.sup.bean.UniformSizeMasterBean;
import com.mapit.sup.exception.SUPBusinessException;


public interface SchoolMasterService {

	/*
	 * List<SchoolMasterBean> getSchoolInformation(Pageable pageable, ProfileBean
	 * userProfileBean,Map<String,String> requestMap);
	 */	
	/*
	 * int getSchoolInformationCounts(Pageable pageable, ProfileBean
	 * userProfileBean, Map<String, String> requestMap);
	 */
	
	/*
	 * List<SchoolClassDetailsBean> getschoolClassDetailsBySchoolCode(Long
	 * schoolCode, Long sessionId); List<SchoolClassDetailsBean>
	 * getschoolClassDetailsBySchoolCodeForOrder(Long schoolCode, Long sessionId);
	 */

	/*
	 * SchoolMasterBean getSchoolInformationBySchoolCode(ProfileBean
	 * userProfileBean,Map<String,String> requestMap);
	 */
	/*
	 * SchoolMasterBean getSchoolInformationBySchoolCodeForOrder(ProfileBean
	 * userProfileBean,Long schoolCode, Long sessionId);
	 */
	
	// Uniform Details Start
	
	/* List<UniformSizeMasterBean> fetchUniformSizeList(); */

	/*
	 * String addUniformSizeDetails(SchoolClassSizeDetailsBean bean) throws
	 * SUPBusinessException;
	 */

	/*
	 * List<SchoolClassSizeDetailsBean> fetchViewUniformSizeDetails(Long
	 * schoolCode);
	 */

    String addSchoolAuthInfo(SchoolMasterBean bean);

	/*
	 * SchoolClassDetailsBean fetchSchoolClassDetailsById(Long classId);
	 */
	/* String updateSchoolClassData(SchoolClassDetailsBean bean); */

	/* SchoolClassSizeDetailsBean fetchUniformSizeDetailsById(Long uniformId); */

	/* String deleteUniformSizeDetails(Long sizeId); */

	/*
	 * String finalizeSchoolInformation(SchoolMasterBean bean, ProfileBean
	 * userProfileBean);
	 */

	/* boolean fetchUniformClassSizeExists(SchoolClassDetailsBean bean); */

	/*
	 * int getfetchSchoolBucketByLocationCounts(Pageable pageable, ProfileBean
	 * userProfileBean, Map<String, String> requestMap);
	 * 
	 * List<SchoolMasterBean> getfetchSchoolBucketByLocation(Pageable pageable,
	 * ProfileBean userProfileBean, Map<String, String> requestMap);
	 */

    // Uniform Details End
	
	// New Session Details Start
	
	String fetchDefaultSessionId();
	
	// New Session Details End
	
}
