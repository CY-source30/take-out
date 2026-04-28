package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


/**
 * 订单的定时任务类
 */
@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;

    // 定时取消超时未支付的订单
    @Scheduled(cron = "0 */1 * * * *")  // 每分钟进行一次检查
    @Transactional(rollbackFor = Exception.class)
    public void cancelOverTimeOrders(){
        LocalDateTime now = LocalDateTime.now();
        log.info("{}开始执行定时任务，检查超时未支付的订单...",now);
        // 获得十五分钟前的时间
        LocalDateTime orderTime = now.plusMinutes(-15);
        // select * from orders where status = 1 and orderTime < orderTime
        Integer status = Orders.PENDING_PAYMENT;
        List<Orders> ordersList = orderMapper.getPaymentOverTime(status,orderTime);


        if (ordersList != null && ! ordersList.isEmpty()) {
            ordersList.forEach(orders -> {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("订单支付时间超时 自动取消");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            });
        }
    }

    // 每天定时处理 派送中的订单 将其状态设置为已完成
    @Scheduled(cron = "0 0 1 * * ?")    // 每天凌晨一点执行
    @Transactional(rollbackFor = Exception.class)
    public void CompleteOrderOnTime() {
        LocalDateTime now = LocalDateTime.now();
        log.info("{}开始执行定时任务，检查派送完成的订单...",now);
        LocalDateTime orderTime = now.plusMinutes(-60);
        Integer status = Orders.DELIVERY_IN_PROGRESS;
        List<Orders> ordersList = orderMapper.getPaymentOverTime(status, orderTime);

        ordersList.forEach(orders -> {
            orders.setStatus(Orders.COMPLETED);
            orderMapper.update(orders);
        });
    }
}
