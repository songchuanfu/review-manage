package com.yirong.review.entity.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 业务用户购买物品发货信息
 */

@Data
public class BizUserPurchaseDeliverDTO implements Serializable {

    @NotNull(message = "用户购买id不能为空")
    private String userPurchaseId;

    @NotNull(message = "快递单号不能为空")
    private String courierNumber;

    @NotNull(message = "快递公司不能为空")
    private String courierCompany;

}
