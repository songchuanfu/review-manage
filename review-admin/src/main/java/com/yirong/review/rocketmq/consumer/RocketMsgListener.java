package com.yirong.review.rocketmq.consumer;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yirong.review.entity.TaskBack;
import com.yirong.review.entity.TaskExecute;
import com.yirong.review.entity.TaskManage;
import com.yirong.review.rocketmq.producer.ConsumeException;
import com.yirong.review.service.ITaskBackService;
import com.yirong.review.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyContext;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 消息监听
 */
@Slf4j
@Component
public class RocketMsgListener implements MessageListenerConcurrently {

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ITaskBackService taskBackService;

    /**
     * 消费消息
     * @param list    msgs.size() >= 1
     *                DefaultMQPushConsumer.consumeMessageBatchMaxSize=1，you can modify here
     *                这里只设置为1，当设置为多个时，list中只要有一条消息消费失败，就会整体重试
     * @param consumeConcurrentlyContext 上下文信息
     * @return 消费状态  成功（CONSUME_SUCCESS）或者 重试 (RECONSUME_LATER)
     */
    @Override
    public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> list, ConsumeConcurrentlyContext consumeConcurrentlyContext) {
       try{
           //消息不等于空情况
           if (!CollectionUtils.isEmpty(list)) {
               //获取topic
               for (MessageExt messageExt : list) {
                   // 解析消息内容
                   String body = new String(messageExt.getBody());
                   log.info("接受到的消息为：{}", body);
                   String tags = messageExt.getTags();
                   String topic = messageExt.getTopic();
                   String msgId = messageExt.getMsgId();
                   String keys = messageExt.getKeys();
                   int reConsume = messageExt.getReconsumeTimes();
                   // 消息已经重试了3次，如果不需要再次消费，则返回成功
                   if (reConsume == 3) {
                       // TODO 补偿信息
                       return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;//根据业务返回是否正常
                   }

                   // 开始处理具体的消息
                   consumerMsgHandler(topic, body, keys);
                   // 业务处理成功
                   return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
                   // 根据不同的topic处理不同的业务 这里以订单消息为例子
                   /*if (MessageCodeEnum.ORDER_MESSAGE_TOPIC.getCode().equals(topic)) {
                       if (MessageCodeEnum.ORDER_TIMEOUT_TAG.getCode().equals(tags)) {
                           //处理你的业务
                           return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;//业务处理成功
                       } else {
                           log.info("未匹配到Tag【{}】" + tags);
                       }
                   }*/
               }
           }
           // 消息消费失败
           //broker会根据设置的messageDelayLevel发起重试，默认16次
           return ConsumeConcurrentlyStatus.RECONSUME_LATER;
       } catch (Exception e) {
           // 调用 handleException 方法处理异常并返回处理结果
           return handleException(e);
       }
    }

    public void consumerMsgHandler(String topic, String body, String keys) {

        log.info("时间:{} 消费topic: {}, keys: {}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()), topic, keys);
        //执行文件转换
        try {
            Map map = objectMapper.readValue(body, Map.class);
            if (map != null){
                if (StringUtil.isNotNullOrEmpty(keys)){
                    if (keys.equalsIgnoreCase("addTaskBack")){//新增任务执行反馈表数据

                        Object map1 = map.get("taskExecuteList");

                        TaskManage taskManage = JSON.parseObject(body, TaskManage.class);
                        List<TaskExecute> taskExecuteList = new ArrayList<>();
                        if (map1 != null){
                            List<Map> tmpList = (ArrayList)map1;
                            for (Map tmpMap : tmpList){
                                taskExecuteList.add(JSON.parseObject(JSON.toJSONString(tmpMap),TaskExecute.class));
                            }
                        }else{
                            taskExecuteList = taskManage.getTaskExecutes();
                        }

                        // taskBackService.delBackEs(taskManage.getId());
                        taskBackService.saveBackEs(taskExecuteList,taskManage);

                    }else if (keys.equalsIgnoreCase("delTaskBack")){//删除任务执行反馈表数据
                        // taskBackService.delBackEs(MapUtils.getString(map, "taskId"));

                    }else if (keys.equalsIgnoreCase("updateTaskBack")){//更新任务执行反馈表数据
                        TaskBack taskBack = JSON.parseObject(body, TaskBack.class);
                        taskBackService.updateBackEs(taskBack);

                    }else{
                        log.error("rocketmq consumer读取消息异常,操作类型type={},不符合业务操作类型", keys);
                        //把异常数据保存到数据库表，用于后期专门处理该异常消息

                    }
                }else{
                    log.error("rocketmq consumer读取消息异常,操作类型type值为空");
                    //把异常数据保存到数据库表，用于后期专门处理该异常消息
                }
            }
        } catch (Exception e) {
                log.error("rocketmq consumer消费消息异常 ", e);
                throw new ConsumeException(e.getMessage());
            }
        }

    /**
     * 异常处理
     *
     * @param e 捕获的异常
     * @return 消息消费结果
     */
    private static ConsumeConcurrentlyStatus handleException(final Exception e) {
        Class exceptionClass = e.getClass();
        if (exceptionClass.equals(UnsupportedEncodingException.class)) {
            log.error(e.getMessage());
        } else if (exceptionClass.equals(ConsumeException.class)) {
            log.error(e.getMessage());
        }
        return ConsumeConcurrentlyStatus.RECONSUME_LATER;
    }
}
