package com.mapit.sup.trade.dto;

public class InventoryListRowDTO {
	public Long id;
	public String warehouseName;
	public Long productMasterId;
	public Long categoryId;
	public Long subCategoryId;
	public Double quantityAvailable;
	//public Double salePrice;
	
	//Fields for UI
	public String productName;
	public String categoryName;
	public Double sellingPrice;
	public String imagePath;
	public Long inventoryId;
	public String supplierId;
	public Double sgst;
	public Double cgst;
	public Double igst;
	
	public String isEnabled;
	public Long minQuantity;
	public Long maxQuantity;
	
	public Double discountedMSP;
	
	public Double discountPercent;
	public Double msp;
	
	public Double discountAmount;
	public Double gstCgstAmount;
	public Double gstSgstAmount;
	public Double gstIgstAmount;
	public Double gstTotalAmount;
	public Double salePrice;
	   
	public Double mrp;
	public Double mrpWithGst;   // derived (MRP + GST)
	public Boolean hasDiscount;
	
	public Double avgRating;
	public Long totalReviews;
	


	     
	
}
