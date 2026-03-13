package com.mapit.sup.trade.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mapit.sup.trade.entity.OrderItem;
import com.mapit.sup.trade.entity.OrderItemStatus;

/**
 *
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	// select sum(quantity) as product_delivered
	// from tbl_order_items
	// where item_status_id=6;
	@Query("SELECT COALESCE(SUM(oi.quantity), 0) " + "FROM OrderItem oi " + "WHERE oi.itemStatus.statusId = :statusId")
	Long totalProductsDelivered(@Param("statusId") Long statusId);

	OrderItem findByOrderItemId(Long orderItemId);

	List<OrderItem> findByOrder_OrderId(Long orderId);

	@Modifying
	@Query(
	    "UPDATE OrderItem oi " +
	    "   SET oi.itemStatus = :itemStatus, " +
	    "       oi.updatedAt = CURRENT_TIMESTAMP " +
	    " WHERE oi.order.orderId = :orderId"
	)
	void updateOrderItemsOnPaymentSuccess(
	    @Param("orderId") Long orderId,
	    @Param("itemStatus") OrderItemStatus itemStatus
	);

	@Query(value = """
            SELECT 
                oi.order_item_id,
                sm.shg_member_code,
                sm.member_name,
                sm.gender,
                sm.social_category,
                sm.ac_no,
                bank.Bank_Name,
                branch.Branch_Name,
                branch.IFSC_Code
            FROM tbl_order_items oi 
            LEFT JOIN trade_product_shg_member_mapping psmm 
                ON oi.product_mapping_id = psmm.product_id
            LEFT JOIN srlm_shg_member sm 
                ON psmm.member_id = sm.shg_member_code
            LEFT JOIN srlm_shg_master smst 
                ON smst.shg_group_code = sm.shg_group_code
            LEFT JOIN data_srlm_bank_master bank 
                ON sm.mem_bank_code = bank.Bank_Code
            LEFT JOIN data_srlm_bank_branch_details branch 
                ON sm.mem_branch_code = branch.Branch_Code
            WHERE oi.order_item_id IN (:orderItemIds)
            """, nativeQuery = true)
	List<Object[]> findShgMembersBankDetailsByOrderItemIds(
			@Param("orderItemIds") List<Long> orderItemIds);

	@Query(value =
			"SELECT " +
					"o.order_id AS orderId, " +    //0
					"o.order_number AS orderNumber, " +//1
					"o.order_date AS orderDate, " + //2
					"o.order_status_id AS orderStatusId, " + //3
					"o.payment_status AS paymentStatus, " + //4
					"o.total_amount AS totalAmount, " + //5
					"o.is_cancelled AS isCancelled, " + //6

					"oi.order_item_id AS orderItemId, " + //7
					"oi.product_sku AS productSku, " + //8
					"oi.product_name AS productName, " +//9
					"oi.quantity AS quantity, " + //10
					"oi.unit_price AS unitPrice, " + //11
					"oi.total_price AS itemTotal, " +//12

					"pm.product_code AS productCode, " +//13
					"pm.product_name AS masterProductName, " + //14
					"pm.hindi_name AS hindiName, " + //15

					"psm.price_msp AS priceMsp, " +//16
					"psm.price_mrp AS priceMrp, " +//17
					"psm.supplier_entity_type AS supplierEntityType, " + //18

					"shg.shg_group_code AS shgGroupCode, " +//19
					"shg.shg_group_name AS shgGroupName, " +//20
					"shg.mobile_no AS shgMobile, " +//21
					"shg.state_id AS stateId, " + //22
					"shg.district_id AS districtId, " +//23
					"shg.block_id AS blockId ," +//24
					" psm.id AS psmId , " + //25
					" oi.is_sanctioned AS isSanctioned , " + //26
					" oi.warehouse_id AS warehouseId " + //27

					"FROM tbl_order_items oi " +

					"INNER JOIN tbl_orders o " +
					"ON o.order_id = oi.order_id " +

					"LEFT JOIN trade_product_master pm " +
					"ON oi.product_id = pm.id " +

					"LEFT JOIN trade_product_supplier_mapping psm " +
					"ON pm.id = psm.product_master_id " +
					"AND oi.seller_id = psm.supplier_id " +

					"LEFT JOIN tbl_shg_registration_details shg " +
					"ON psm.supplier_id = shg.shg_group_code " +

					"WHERE  oi.is_sanctioned =0 AND oi.item_status_id =6 " +   //oi.item_status_id =  AND


					"ORDER BY o.order_date DESC, oi.order_item_id ASC ",
			nativeQuery = true)
	List<Object[]> fetchShgPaymentReport();

	@Query(value =
			"SELECT " +
					"o.order_id AS orderId, " +
					"o.order_number AS orderNumber, " +
					"o.order_date AS orderDate, " +
					"o.order_status_id AS orderStatusId, " +
					"o.payment_status AS paymentStatus, " +
					"o.total_amount AS totalAmount, " +
					"o.is_cancelled AS isCancelled, " +

					"oi.order_item_id AS orderItemId, " +
					"oi.product_sku AS productSku, " +
					"oi.product_name AS productName, " +
					"oi.quantity AS quantity, " +
					"oi.unit_price AS unitPrice, " +
					"oi.total_price AS itemTotal, " +

					"pm.product_code AS productCode, " +
					"pm.product_name AS masterProductName, " +
					"pm.hindi_name AS hindiName, " +

					"psm.price_msp AS priceMsp, " +
					"psm.price_mrp AS priceMrp, " +
					"psm.supplier_entity_type AS supplierEntityType, " +

					"shg.shg_group_code AS shgGroupCode, " +
					"shg.shg_group_name AS shgGroupName, " +
					"shg.mobile_no AS shgMobile, " +
					"shg.state_id AS stateId, " +
					"shg.district_id AS districtId, " +
					"shg.block_id AS blockId ," +
					" psm.id AS psmId ," +
					" oi.is_sanctioned AS isSanctioned , " +
					" oi.warehouse_id AS warehouseId " + //27

					"FROM tbl_order_items oi " +

					"INNER JOIN tbl_orders o " +
					"ON o.order_id = oi.order_id " +

					"LEFT JOIN trade_product_master pm " +
					"ON oi.product_id = pm.id " +

					"LEFT JOIN trade_product_supplier_mapping psm " +
					"ON pm.id = psm.product_master_id " +
					"AND oi.seller_id = psm.supplier_id " +

					"LEFT JOIN tbl_shg_registration_details shg " +
					"ON psm.supplier_id = shg.shg_group_code " +

					" WHERE oi.order_item_id IN (:orderItemIds) " +
					//oi.item_status_id =  AND

					"ORDER BY o.order_date DESC, oi.order_item_id ASC ",
			nativeQuery = true)
	List<Object[]> fetchShgPaymentReportByOrderItemId(@Param("orderItemIds") List<Long> orderItemIds);

}
