package com.yirong.review.service;

import java.util.Map;

/**
 * @Author: Wubt
 * @Date: 2021/11/15 19:04
 * @Description:  kafka服务接口
 * @Version 1.0
 * @Modified By:
 */

public interface IKafkaService {

    /**
     * 生产者发送消息
     * @param topic 主题
     * @param map   消息
     */
    void sendMsg(String topic, Map map);

}
