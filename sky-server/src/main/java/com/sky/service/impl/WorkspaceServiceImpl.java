package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.service.ShowDataService;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class WorkspaceServiceImpl implements WorkspaceService {

    @Autowired
    private ShowDataService showDataService;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetMealMapper setMealMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public BusinessDataVO getBusinessData() {
        LocalDate today = LocalDate.now();
        return showDataService.getBusinessData(today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }

    @Override
    public SetmealOverViewVO getSetmealOverView() {
        return SetmealOverViewVO.builder()
                .sold(defaultInt(setMealMapper.countByStatus(StatusConstant.ENABLE)))
                .discontinued(defaultInt(setMealMapper.countByStatus(StatusConstant.DISABLE)))
                .build();
    }

    @Override
    public DishOverViewVO getDishOverView() {
        return DishOverViewVO.builder()
                .sold(defaultInt(dishMapper.countByStatus(StatusConstant.ENABLE)))
                .discontinued(defaultInt(dishMapper.countByStatus(StatusConstant.DISABLE)))
                .build();
    }

    @Override
    public OrderOverViewVO getOrderOverView() {
        LocalDate today = LocalDate.now();
        LocalDateTime beginTime = today.atStartOfDay();
        LocalDateTime endTime = today.plusDays(1).atStartOfDay();

        return OrderOverViewVO.builder()
                .waitingOrders(defaultInt(orderMapper.countByTimeAndStatus(beginTime, endTime, Orders.TO_BE_CONFIRMED)))
                .deliveredOrders(defaultInt(orderMapper.countByTimeAndStatus(beginTime, endTime, Orders.CONFIRMED)))
                .completedOrders(defaultInt(orderMapper.countByTimeAndStatus(beginTime, endTime, Orders.COMPLETED)))
                .cancelledOrders(defaultInt(orderMapper.countByTimeAndStatus(beginTime, endTime, Orders.CANCELLED)))
                .allOrders(defaultInt(orderMapper.countByTime(beginTime, endTime)))
                .build();
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}
