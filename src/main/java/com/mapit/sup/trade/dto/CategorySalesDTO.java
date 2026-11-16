package com.mapit.sup.trade.dto;

public class CategorySalesDTO {
	
	private String categoryName;
    private Long totalOrders;
    private Double percentage;
    
    
	public String getCategoryName() {
		return categoryName;
	}
	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}
	public Long getTotalOrders() {
		return totalOrders;
	}
	public void setTotalOrders(Long totalOrders) {
		this.totalOrders = totalOrders;
	}
	public Double getPercentage() {
		return percentage;
	}
	public void setPercentage(Double percentage) {
		this.percentage = percentage;
	}
	public CategorySalesDTO(String categoryName, Long totalOrders, Double percentage) {
		super();
		this.categoryName = categoryName;
		this.totalOrders = totalOrders;
		this.percentage = percentage;
	}
    
    
    
}