package com.sky.service;

import com.sky.dto.*;
import com.sky.result.PageResult;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;

public interface OrderService {
    OrderSubmitVO orderSubmit(OrdersSubmitDTO ordersSubmitDTO);

    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    void paySuccess(String outTradeNo);

    PageResult getHistoryPaymentList(Integer page, Integer pageSize, Integer status);

    OrderVO getPaymentById(Long id);

    void moreOnePayment(Long id);

    void cancelPayment(OrdersCancelDTO ordersCancelDTO);

    /*
     * 此处开始为服务端 订单管理模块
     * */
    PageResult getOrderByCondition(OrdersPageQueryDTO ordersPageQueryDTO);

    OrderStatisticsVO getOrderStatistics();

    void completeOrder(Long id);

    void cancelOrder(OrdersCancelDTO ordersCancelDTO);

    void rejectOrder(OrdersRejectionDTO ordersRejectionDTO);

    void confirmOrder(OrdersConfirmDTO ordersConfirmDTO);

    void deliveryOrder(Long id);

    void reminderOrder(Long id);
}
