package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.entity.Orders;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("adminOrderController")
@RequestMapping("/admin/order")
@Slf4j
@Api("后台订单相关接口")
public class OrderController {
    @Autowired
    private OrderService orderService;

    // 这里是get方式的请求 不能使用@requestbody注解 封装接受的对象 但是
    // 可以使用@modelAttribute注解 来封装接受的对象 并且这个注解是可以省略的
    @ApiOperation("订单分页展示接口")
    @GetMapping("/conditionSearch")
    public Result<PageResult> getOrderByCondition(@ModelAttribute OrdersPageQueryDTO ordersPageQueryDTO) {
        log.info("查询的条件为{}", ordersPageQueryDTO);
        PageResult pr = orderService.getOrderByCondition(ordersPageQueryDTO);
        return Result.success(pr);
    }

    @ApiOperation("根据id查看具体订单")
    @GetMapping("/details/{id}")
    public Result<Orders> getOrderById(@PathVariable Long id) {
        log.info("需要查询的id是{}", id);
        OrderVO orderVO = orderService.getPaymentById(id);
        return Result.success(orderVO);
    }

    @ApiOperation("各个状态订单数量统计")
    @GetMapping("/statistics")
    public Result<OrderStatisticsVO> getOrderStatistics() {
        OrderStatisticsVO orderStatisticsVO = orderService.getOrderStatistics();
        return Result.success(orderStatisticsVO);
    }

    @ApiOperation("取消订单接口")
    @PutMapping("cancel")
    public Result cancelOrder(@RequestBody OrdersCancelDTO ordersCancelDTO) {
        orderService.cancelOrder(ordersCancelDTO);
        return Result.success();
    }

    @ApiOperation("完成订单接口")
    @PutMapping("complete/{id}")
    public Result completeOrder(@PathVariable Long id) {
        orderService.completeOrder(id);
        return Result.success();
    }

    @ApiOperation("拒单接口")
    @PutMapping("/rejection")
    public Result rejectOrder(@RequestBody OrdersRejectionDTO ordersRejectionDTO) {
        orderService.rejectOrder(ordersRejectionDTO);
        return Result.success();
    }

    @ApiOperation("接单接口")
    @PutMapping("/confirm")
    public Result confirmOrder(@RequestBody OrdersConfirmDTO ordersConfirmDTO) {
        orderService.confirmOrder(ordersConfirmDTO);
        return Result.success();
    }

    @ApiOperation("派送订单接口")
    @PutMapping("delivery/{id}")
    public Result deliveryOrder(@PathVariable Long id) {
        orderService.deliveryOrder(id);
        return Result.success();
    }
}
