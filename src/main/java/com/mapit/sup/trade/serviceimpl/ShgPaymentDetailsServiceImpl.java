package com.mapit.sup.trade.serviceimpl;

import com.mapit.sup.trade.dto.CreateSanctionOrderResponse;
import com.mapit.sup.trade.dto.ShgMemberBankDetailsDto;
import com.mapit.sup.trade.dto.ShgPaymentDetailsReportDto;
import com.mapit.sup.trade.entity.OrderItem;
import com.mapit.sup.trade.entity.SanctionOrderMemberDetail;
import com.mapit.sup.trade.repository.OrderItemRepository;
import com.mapit.sup.trade.repository.SanctionOrderMemberDetailRepository;
import com.mapit.sup.trade.service.ShgPaymentDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ShgPaymentDetailsServiceImpl implements ShgPaymentDetailsService {

    @Autowired
    OrderItemRepository orderItemRepository;



    @Autowired
    SanctionOrderMemberDetailRepository sanctionOrderMemberDetailRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<ShgPaymentDetailsReportDto> getShgPaymentDetailsReport() {


        // 1 Fetch main report rows
        List<Object[]> reportRows = orderItemRepository.fetchShgPaymentReport();

        if (reportRows == null || reportRows.isEmpty()) {
            return new ArrayList<>();
        }


        // 2 Extract all orderItemIds
        List<Long> orderItemIds = extractOrderItemIds(reportRows);


//        // 3️ Fetch all members in ONE query (IMPORTANT OPTIMIZATION)
//        List<Object[]> memberRows =
//                orderItemRepository.findShgMembersBankDetailsByOrderItemIds(orderItemIds);

        // 4️ Group members by orderItemId
        Map<Long, List<ShgMemberBankDetailsDto>> memberMap = fetchAndGroupMembers(orderItemIds);

        // 5️ Build Final Report DTO list

        List<ShgPaymentDetailsReportDto> result = buildReportList(reportRows,memberMap);

        return result;

    }

    @Override
    public List<ShgPaymentDetailsReportDto> getShgPaymentDetailsByOrderItemId(List<Long> orderItemIds) {


        List<Object []> reportRows =orderItemRepository.fetchShgPaymentReportByOrderItemId(orderItemIds);

        if (reportRows == null || reportRows.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long ,List<ShgMemberBankDetailsDto>> memberMap =fetchAndGroupMembers(orderItemIds);

        List<ShgPaymentDetailsReportDto> result =buildReportList(reportRows,memberMap);

        return result;

    }

    @Transactional
    @Override
    public CreateSanctionOrderResponse createSanctionOrder(List<Long> orderItemIds) {

        System.out.println("inside Service");

        CreateSanctionOrderResponse response =new CreateSanctionOrderResponse();

        try{


        List<ShgPaymentDetailsReportDto> selectedItems = getShgPaymentDetailsByOrderItemId(orderItemIds);

        Integer sanctionOrderNumber=generateSanctionOrderNo();

        int count=0;

        for (ShgPaymentDetailsReportDto dto : selectedItems) {


            if (dto.getSanctioned()==true){
                continue;
            }

            Long orderItemId = dto.getOrderItemId();

            Long membersCount=(long) dto.getMemberBankDetailsDtoList().size();


            BigDecimal qty = toBigDecimal(dto.getQuantity());
            BigDecimal itemAmount = dto.getPriceMrp(); //MRP as actual price of product for shg
            BigDecimal totalAmount = qty.multiply(itemAmount);
            BigDecimal individualAmount =totalAmount.divide(toBigDecimal(membersCount),2, RoundingMode.HALF_UP);


            List<SanctionOrderMemberDetail> memberDetailsList =new ArrayList<>();
            for (ShgMemberBankDetailsDto m : dto.getMemberBankDetailsDtoList()){
                     SanctionOrderMemberDetail memberEntity =new SanctionOrderMemberDetail();

                     memberEntity.setSanctionOrderNumber(sanctionOrderNumber);

                     memberEntity.setShgMemberName(m.getMemberName());
                     memberEntity.setShgMemberCode(m.getShgMemberCode());
                     memberEntity.setGender(m.getGender());
                     memberEntity.setSocialCategory(m.getSocialCategory());
                     memberEntity.setAccountNumber(m.getAccountNumber());
                     memberEntity.setBankName(m.getBankName());
                     memberEntity.setBranchName(m.getBranchName());
                     memberEntity.setIfscCode(m.getIfscCode());
                     memberEntity.setIndividualAmount(individualAmount);
                    // memberEntity.setAddress();
                    // memberEntity.setMobileNo();
                     memberEntity.setOrderItemId(orderItemId);
                     memberEntity.setOrderId(dto.getOrderId());
                     memberEntity.setOrderNo(dto.getOrderNumber());
                     memberEntity.setSanctionOrderStatusId(null);
                     memberEntity.setShgCode(dto.getShgGroupCode());
                     memberEntity.setShgMobile(dto.getShgMobile());
                     memberEntity.setShgName(dto.getShgGroupName());
                     memberEntity.setPsmId(dto.getPsmId());
                     memberEntity.setProductName(dto.getProductName());
                     memberEntity.setWarehouseId(dto.getWarehouseId());
                     memberEntity.setStateId(dto.getStateId());
                     memberEntity.setDistrictId(dto.getDistrictId());
                     memberEntity.setBlockId(dto.getBlockId());

                     memberDetailsList.add(memberEntity);
                     count++;
            }

            sanctionOrderMemberDetailRepository.saveAll(memberDetailsList);

            OrderItem existingOrderItem = orderItemRepository.findByOrderItemId(orderItemId);
            existingOrderItem.setSanctioned(true);
            orderItemRepository.save(existingOrderItem);

        }



        response.setSuccess(true);
        response.setSanctionOrderNumber(sanctionOrderNumber);
        response.setMessage("Sanction Order(s) Created Successfully");
        response.setMembersCount(count); //total members per sanction-order

        return response;
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Failed to create sanction order: " + e.getMessage());
            return response;
        }
    }


    //-----------------------------Helper--------------------------------------------------------------------------------------------------------

    private Integer generateSanctionOrderNo() {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO sanction_order_number_sequence VALUES (NULL)",
                    Statement.RETURN_GENERATED_KEYS
            );
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    private List<Long> extractOrderItemIds (List<Object []> rows){

        List<Long> itemIds =new ArrayList<>();

        for (Object [] row : rows){
            itemIds.add(toLong(row[7]));
        }
        return itemIds;
    }

    private Map<Long,List<ShgMemberBankDetailsDto>> fetchAndGroupMembers(List<Long> itemIds){

        List<Object []> memberRows= orderItemRepository.findShgMembersBankDetailsByOrderItemIds(itemIds);

        Map<Long,List<ShgMemberBankDetailsDto>> memberMap= new HashMap<>();

        for(Object [] m :memberRows){
            Long itemId= toLong(m[0]);

            ShgMemberBankDetailsDto dto = mapMemberRowToDto(m);

           if (!memberMap.containsKey(itemId)){
               memberMap.put(itemId,new ArrayList<>());
           }
           memberMap.get(itemId).add(dto);
        }
        return memberMap;
    }

    private List<ShgPaymentDetailsReportDto> buildReportList(
            List<Object[]> reportRows , Map<Long,List<ShgMemberBankDetailsDto>> memberMap
    ){
        List<ShgPaymentDetailsReportDto> result =new ArrayList<>();

        for(Object [] row :reportRows){

            Long itemId=toLong(row[7]);

            ShgPaymentDetailsReportDto dto =mapReportRowToDto(row);

            dto.setMemberBankDetailsDtoList(memberMap.getOrDefault(itemId,Collections.emptyList()));

            result.add(dto);
        }

        return result;
    }

    private ShgMemberBankDetailsDto mapMemberRowToDto(Object[] m) {
        return new ShgMemberBankDetailsDto(
          toStr(m[1]),
          toStr(m[2]),
          toStr(m[3]),
          toStr(m[4]),
          toStr(m[5]),
          toStr(m[6]),
          toStr(m[7]),
          toStr(m[8])
        );
    }

    private ShgPaymentDetailsReportDto mapReportRowToDto(Object [] r){

        ShgPaymentDetailsReportDto dto =new ShgPaymentDetailsReportDto();

        dto.setOrderId(toLong(r[0]));
        dto.setOrderNumber(toStr(r[1]));
        dto.setOrderDate((LocalDateTime) r[2]);
        dto.setOrderStatusId(toLong(r[3]));
        dto.setPaymentStatus(toStr(r[4]));
        dto.setTotalAmount(toBigDecimal(r[5]));
        dto.setCancelled((Boolean) r[6]);

        Long orderItemId =toLong(r[7]);

        dto.setOrderItemId(orderItemId);
        dto.setProductSku(toStr(r[8]));
        dto.setProductName(toStr(r[9]));
        dto.setQuantity(toLong(r[10]));
        dto.setUnitPrice(toBigDecimal(r[11]));
        dto.setItemTotal(toBigDecimal(r[12]));

        dto.setProductCode(toStr(r[13]));
        dto.setMasterProductName(toStr(r[14]));
        dto.setHindiName(toStr(r[15]));

        dto.setPriceMsp(toBigDecimal(r[16]));
        dto.setPriceMrp(toBigDecimal(r[17])); //mrp is actual price given to shg member
        dto.setSupplierEntityType(toStr(r[18]));

        dto.setShgGroupCode(toStr(r[19]));
        dto.setShgGroupName(toStr(r[20]));
        dto.setShgMobile(toStr(r[21]));
        dto.setStateId(toLong(r[22]));
        dto.setDistrictId(toLong(r[23]));
        dto.setBlockId(toLong(r[24]));
        dto.setPsmId(toLong(r[25]));

        //dto.setSanctioned(sanctionOrderMasterRepository.existsByOrderItemId(orderItemId));
          dto.setSanctioned((Boolean) r[26]);
          dto.setWarehouseId(toLong(r[27]));
          return dto;

    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        return new BigDecimal(value.toString());
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Long) return (Long) val;
        if (val instanceof Number) return ((Number) val).longValue();
        return Long.valueOf(val.toString());
    }

    private Integer toInt(Object val) {
        if (val == null) return null;
        if (val instanceof Integer) return (Integer) val;
        if (val instanceof Number) return ((Number) val).intValue();
        return Integer.valueOf(val.toString());
    }

    private String toStr(Object val){
        return val == null ? null : val.toString();
    }


}
