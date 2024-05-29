package com.yirong.review.rocketmq.enums;


import java.util.ArrayList;
import java.util.List;

/**
 * 定义topic列表
 */
public class MessageTopic {

    //在这里添加topic 用于批量订阅
    public List<String> RocketMQTopicList(){
        List<String> getTopicLists=new ArrayList<>();
        //系统消息
        getTopicLists.add("system-message");
        //用户消息
        getTopicLists.add("user-message");
        //订单消息
        getTopicLists.add("order-message");

        // 网评任务消息
        getTopicLists.add(MessageCodeEnum.TASK_MANAGE_MESSAGE_TOPTC.getCode());
        // 网评任务执行消息
        getTopicLists.add(MessageCodeEnum.TASK_BACK_MESSAGE_TOPTC.getCode());
        return getTopicLists;
    }

}
