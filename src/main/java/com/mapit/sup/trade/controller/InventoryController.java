package com.mapit.sup.trade.controller;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mapit.sup.bean.ProfileBean;
import com.mapit.sup.constants.Constants;
import com.mapit.sup.service.CommonService;
import com.mapit.sup.trade.dto.ApiPage;
import com.mapit.sup.trade.dto.InventoryDTO;
import com.mapit.sup.trade.dto.InventoryHistoryDTO;
import com.mapit.sup.trade.dto.InventoryListRowDTO;
import com.mapit.sup.trade.dto.WarehouseDTO;
import com.mapit.sup.trade.repository.WarehouseRepository;
import com.mapit.sup.trade.service.InventoryService;
import com.mapit.sup.trade.service.WarehouseService;
import com.mapit.sup.util.SUPUtil;

import jakarta.servlet.http.HttpServletRequest;

@Validated
@RestController
@RequestMapping("/api")
public class InventoryController {

	private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);

	@Autowired
	private WarehouseService warehouseService;

	@Autowired
	private InventoryService inventoryService;
	
	@Autowired
	private CommonService commonService;
	
	@Autowired
    private WarehouseRepository warehouseRepository;

// Warehouses
	@PostMapping("/warehouses")
	public WarehouseDTO createWarehouse(@RequestBody WarehouseDTO dto) {
		logger.info("Create warehouse request received");
		return warehouseService.create(dto);
	}

	@GetMapping("/warehouses/{id}")
	public WarehouseDTO getWarehouse(@PathVariable Long id) {
		logger.info("Fetch warehouse with id={}", id);
		return warehouseService.get(id);
	}

/*	@GetMapping("/warehouses")
	public ApiPage<WarehouseDTO> listWarehouses(@RequestParam(required = false) Integer districtId,
			@RequestParam(required = false) Integer blockId, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		logger.info("List warehouses districtId={}, blockId={}, page={}, size={}", districtId, blockId, page, size);

		return warehouseService.list(districtId, blockId, page, size);
	}
*/
	
	@GetMapping("/warehouses")
	public ApiPage<WarehouseDTO> listWarehouses(
	        @RequestParam(required = false) Integer districtId,
	        @RequestParam(required = false) Integer blockId,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        HttpServletRequest request) {

	    logger.info("List warehouses districtId={}, blockId={}, page={}, size={}", districtId, blockId, page, size);

	    Long warehouseId = null;

	    User user = SUPUtil.getUserDetail();
	    if (user != null) {
	        try {
	            ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
	            if (userProfileBean != null
	                    && userProfileBean.getUser() != null
	                    && userProfileBean.getUser().getRole() != null) {
	                String role = userProfileBean.getUser().getRole().getRoleCode();
	                logger.info("Logged in user role: {}", role);
	                if (role.contains(Constants.ROLE_WAREHOUSE)) {
	                    warehouseId = warehouseRepository.findWarehouseIdbyOfficeId(
	                        userProfileBean.getOffice().getOfficeId()
	                    );
	                    logger.info("Resolved warehouseId for warehouse user: {}", warehouseId);
	                }
	            }
	        } catch (Exception e) {
	            logger.warn("Could not resolve user profile, proceeding without warehouse filter: {}", e.getMessage());
	        }
	    }

	    return warehouseService.list(districtId, blockId, page, size, warehouseId);
	}
	
	
// Inventory
	@PostMapping("/inventory")
	public InventoryDTO upsertInventory(@RequestBody InventoryDTO dto,
			@RequestHeader(value = "X-Actor", required = false) String actor) {
		String resolvedActor = (actor != null && !actor.trim().isEmpty()) ? actor : "api";
		logger.info("Upsert inventory request by actor={}", resolvedActor);
		return inventoryService.upsert(dto, resolvedActor);
	}

/*GetMapping("/inventory")
	public ApiPage<InventoryListRowDTO> listInventory(@RequestParam(required = false) Integer districtId,
			@RequestParam(required = false) Integer blockId, @RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) Long subCategoryId, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		logger.info("List inventory districtId={}, blockId={}, categoryId={}, subCategoryId={}, page={}, size={}",
				districtId, blockId, categoryId, subCategoryId, page, size);

		return inventoryService.list(districtId, blockId, categoryId, subCategoryId, page, size);
	}*/
//******************warehouse user based inventory view**************************
	
	@GetMapping("/inventory")
	public ApiPage<InventoryListRowDTO> listInventory(
	        @RequestParam(required = false) Integer districtId,
	        @RequestParam(required = false) Integer blockId,
	        @RequestParam(required = false) Long categoryId,
	        @RequestParam(required = false) Long subCategoryId,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        HttpServletRequest request) {

	    logger.info("List inventory districtId={}, blockId={}, categoryId={}, subCategoryId={}, page={}, size={}",
	            districtId, blockId, categoryId, subCategoryId, page, size);

	    String compQuery = null;

	    User user = SUPUtil.getUserDetail();
	    if (user != null) {
	        try {
	            ProfileBean userProfileBean = commonService.getLoggedInUserDetails(user, request);
	            if (userProfileBean != null
	                    && userProfileBean.getUser() != null
	                    && userProfileBean.getUser().getRole() != null) {

	                String role = userProfileBean.getUser().getRole().getRoleCode();
	                logger.info("Logged in user role: {}", role);

	                if (role.contains(Constants.ROLE_WAREHOUSE)) {
	                    Long warehouseId = warehouseRepository.findWarehouseIdbyOfficeId(
	                        userProfileBean.getOffice().getOfficeId()
	                    );
	                    logger.info("Warehouse id is: {}", warehouseId);
	                    compQuery = "AND i.warehouse_id = " + warehouseId;
	                }
	            }
	        } catch (Exception e) {
	            logger.warn("Could not resolve user profile, proceeding as guest: {}", e.getMessage());
	        }
	    } else {
	        logger.info("No authenticated user — returning full inventory");
	    }

	    return inventoryService.list(compQuery, districtId, blockId, categoryId, subCategoryId, page, size);
	}
//*******************************************************************************
	@GetMapping("/inventory/{id}")
	public InventoryDTO getInventory(@PathVariable Long id) {
		logger.info("Fetch inventory with id={}", id);
		return inventoryService.get(id);
	}

	@GetMapping("/inventory/{id}/history")
	public java.util.List<InventoryHistoryDTO> history(@PathVariable Long id) {
		logger.info("Fetch inventory history for id={}", id);
		return inventoryService.history(id);
	}

// ------------- NEW: IMAGE UPLOAD ENDPOINT -------------
//	@PostMapping("/inventory/{id}/images")
//	public InventoryDTO uploadInventoryImages(@PathVariable Long id, @RequestParam("files") List<MultipartFile> files,
//			@RequestHeader(value = "X-Actor", required = false) String actor) {
//		if (actor == null)
//			actor = "api";
//		return inventoryService.saveImages(id, files, actor);
//	}
	@PostMapping("/inventory/{id}/images")
	public InventoryDTO uploadInventoryImages(@PathVariable Long id, @RequestParam("files") List<MultipartFile> files,
			@RequestParam("indexes") List<Integer> indexes,
			@RequestHeader(value = "X-Actor", required = false) String actor) throws IOException {
		String resolvedActor = (actor != null && !actor.trim().isEmpty()) ? actor : "api";
		if (files == null || files.isEmpty()) {
			throw new IllegalArgumentException("Image files cannot be empty");
		}

		if (indexes == null || indexes.isEmpty()) {
			throw new IllegalArgumentException("Indexes cannot be empty");
		}

		if (files.size() != indexes.size()) {
			throw new IllegalArgumentException("Files and indexes size must match");
		}

		logger.info("Upload {} images for inventoryId={} by actor={}", files.size(), id, resolvedActor);

		return inventoryService.saveImages(id, files, indexes, resolvedActor);
	}

	@PutMapping("/{id}/quantity")
	public ResponseEntity<InventoryDTO> updateQuantity(@PathVariable Long id, @RequestParam Double quantity,
			@RequestHeader("X-Actor") String actor) {
		if (quantity == null) {
			throw new IllegalArgumentException("Quantity cannot be null");
		}
		logger.info("Update inventory quantity inventoryId={}, quantity={}, actor={}", id, quantity, actor);
		return ResponseEntity.ok(inventoryService.updateQuantityAvailable(id, quantity, actor));
	}

//	@PutMapping("/{id}/quantity-available")
//    public ResponseEntity<InventoryDTO> updateQuantityAvailable(
//            @PathVariable("id") Long inventoryId,
//            @RequestParam("quantity") Double quantityAvailable,
//            @RequestHeader("X-Actor") String actor
//    ) {
//        InventoryDTO dto =
//                inventoryService.updateQuantityAvailable(inventoryId, quantityAvailable, actor);
//        return ResponseEntity.ok(dto);
//    }

	@PostMapping(value = "/inventory/update-by-mapping/{pmsId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<InventoryDTO> updateByMapping(@PathVariable("pmsId") Long productMappingId,
			@ModelAttribute InventoryDTO dto) {

		logger.info("Fetch inventory by PMS ID={}", productMappingId);
		if (dto == null) {
			throw new IllegalArgumentException("Inventory data cannot be null");
		}
		dto.setProductMappingId(productMappingId);
		logger.info("Update inventory by productMappingId={}, mrp={}", productMappingId, dto.getMrp());

		InventoryDTO updated = inventoryService.updateByProductMappingWithImages(dto, "SYSTEM");

		return ResponseEntity.ok(updated);
	}

	@GetMapping("/inventory/pmsId/{pmsId}")
	public boolean isPmsIdExist(@PathVariable Long pmsId) {
		return inventoryService.isProductMappingExist(pmsId);
	}

	@GetMapping("/inventory/by-pms-id/{pmsId}")
	public ResponseEntity<InventoryDTO> getByProductMappingId(@PathVariable Long pmsId) {
		logger.info("Fetch inventory by PMS ID={}", pmsId);
		InventoryDTO dto = inventoryService.getByProductMappingId(pmsId);
		if (dto == null) {
			logger.warn("Inventory not found for PMS ID={}", pmsId);
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(dto);
	}
	
	
	@GetMapping("/inventory/supplierId/{supplierId}")
	public List<InventoryDTO> getInventoryByShgCode(@PathVariable("supplierId") String supplierId,
			@RequestParam(value = "categoryId", required = false) Long categoryId,
			@RequestParam(value = "subCategoryId", required = false) Long subCategoryId,
			@RequestParam(value = "search", required = false) String search){
		System.out.println("I am inside getInventoryByShgCode controller");
		
		return inventoryService.getInventoryByShgCode(supplierId, categoryId, subCategoryId, search);
	}

}
