package com.yirong.review.userpoint;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yirong.csp.common.vo.Result;
import com.yirong.review.entity.UserPoints;
import com.yirong.review.service.IUserPointsService;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户积分
 *
 * @author Administrator
 * @date 2024/05/09 14:10
 **/
@RunWith(SpringRunner.class)
@SpringBootTest
public class Test {

    @Autowired
    private IUserPointsService UserPointsService;


    public static void main(String[] args) {

    }


    public Result<UserPoints> queryUserPointTotal(String userId) {
        List<UserPoints> userPointsList = UserPointsService.list(new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        // 使用Stream API进行分组和求和
        Map<String, Integer> totalPointsByUserId = userPointsList.stream()
                .collect(Collectors.groupingBy(
                        UserPoints::getUserId, // 按userId分组
                        Collectors.summingInt(UserPoints::getJfNum) // 计算每个组的总积分
                ));
        System.out.println("totalPointsByUserId: " + totalPointsByUserId);
        return null;
    }
}
