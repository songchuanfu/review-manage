package com.yirong.review.entity;

import com.yirong.csp.common.entity.BaseEntity;
import lombok.Data;

/**
 * 短信发送
 *
 * @author Administrator
 * @date 2024/05/31 11:28
 **/

@Data
public class NoticeMsg extends BaseEntity {

    private String msgContent;;
    private String receiverName;
    private String mobile;;
    private String province;
    private String modular;
    private String title;;
}
