package com.yirong.review.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yirong.review.service.IKafkaService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: Wubt
 * @Date: 2021/11/15 19:14
 * @Description: kafka生产者服务
 * @Version 1.0
 * @Modified By:
 */

@Slf4j
@Service
public class IKafkaServiceImpl implements IKafkaService {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${spring.kafka.template.default-topic:topic-wp-transcode}")
    private String defaultTopic;


    @Override
    public void sendMsg(String topic, Map map) {
        String value = null;
        if (StringUtils.isEmpty(topic)) {
            topic = defaultTopic;
        }

        try {
            value = objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            log.error("kafka producer发送消息异常", e);
        }

        kafkaTemplate.send(topic, value);
    }

}
