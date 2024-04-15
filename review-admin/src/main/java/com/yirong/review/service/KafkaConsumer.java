package com.yirong.review.service;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yirong.csp.common.entity.User;
import com.yirong.review.entity.TaskBack;
import com.yirong.review.entity.TaskExecute;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.es.model.EsArticleData;
import com.yirong.review.es.model.EsRequestModel;
import com.yirong.review.es.service.IEsService;
import com.yirong.review.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author: Wubt
 * @Date: 2021/12/3 11:29
 * @Description: kafka消费者监听
 * @Version 1.0
 * @Modified By:
 */

@Component
@Slf4j
public class KafkaConsumer {

    @Autowired
    private IEsService esService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ITaskManageService taskManageService;
    @Autowired
    private ITaskBackService taskBackService;

    /**
     * @return void
     * @Title 指定topic、partition、offset消费
     * @Description 同时监听topic1和topic2，监听topic1的0号分区、topic2的 "0号和1号" 分区，指向1号分区的offset初始值为8
     * @Param [record]
     **/
    @KafkaListener(id = "consumer1", groupId = "${spring.kafka.consumer.group-id}", topicPartitions = {
            @TopicPartition(topic = "${spring.kafka.template.default-topic}", partitions = {"${spring.kafka.consumer.partion.first}", "${spring.kafka.consumer.partion.second}"})
//            ,@TopicPartition(topic = "topic2", partitions = "0", partitionOffsets = @PartitionOffset(partition = "1", initialOffset = "8"))
    })
    public void onMessage(ConsumerRecord<String, String> record) {

        log.info("时间:{} 消费topic: {} |分区index: {}|offset: {} |一条消息: {}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), record.topic(), record.partition(), record.offset(), record.value());
        //执行文件转换
        String value = record.value();
        Map map = null;
        try {
            map = objectMapper.readValue(value, Map.class);
            if (map != null){
                String type = MapUtils.getString(map, "type");
                if (StringUtil.isNotNullOrEmpty(type)){
                    if (type.equalsIgnoreCase("addTaskBack")){//新增任务执行反馈表数据

                        Object map1 = map.get("taskExecuteList");

                        Map map2 = MapUtils.getMap(map, "taskManage");
                        TaskManage taskManage = JSON.parseObject(JSON.toJSONString(map2),TaskManage.class);
                        List<TaskExecute> taskExecuteList = new ArrayList<>();
                        if (map1 != null){
                            List<Map> tmpList = (ArrayList)map1;
                            for (Map tmpMap : tmpList){
                                taskExecuteList.add(JSON.parseObject(JSON.toJSONString(tmpMap),TaskExecute.class));
                            }
                        }else{
                            taskExecuteList = taskManage.getTaskExecutes();
                        }

                        taskBackService.delBackEs(taskManage.getId());
                        taskBackService.saveBackEs(taskExecuteList,taskManage);

                    }else if (type.equalsIgnoreCase("delTaskBack")){//删除任务执行反馈表数据
                        taskBackService.delBackEs(MapUtils.getString(map, "taskId"));

                    }else if (type.equalsIgnoreCase("updateTaskBack")){//更新任务执行反馈表数据
                        Map map3 = MapUtils.getMap(map, "taskBack");
                        TaskBack taskBack = JSON.parseObject(JSON.toJSONString(map3), TaskBack.class);
                        taskBackService.updateBackEs(taskBack);

                    }else{
                        log.error("kafka consumer读取消息异常,操作类型type={},不符合业务操作类型", type);
                        //把异常数据保存到数据库表，用于后期专门处理该异常消息

                    }
                }else{
                    log.error("kafka consumer读取消息异常,操作类型type值为空");
                    //把异常数据保存到数据库表，用于后期专门处理该异常消息


                }
            }
//            ack.acknowledge();//手动提交offset
        } catch (Exception e) {
            log.error("kafka consumer消费消息异常 {}", e);
        }finally {
//            ack.acknowledge();//手动提交offset
        }

    }

}
