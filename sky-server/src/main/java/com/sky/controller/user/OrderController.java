package com.sky.controller.user;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/order")
@Slf4j
@Api("用户订单相关接口")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @ApiOperation("用户下单相关接口")
    @PostMapping("/submit")
    public Result<OrderSubmitVO> orderSubmit(@RequestBody OrdersSubmitDTO ordersSubmitDTO) {
        log.info("用户下单的信息为：{}", ordersSubmitDTO);
        OrderSubmitVO orderSubmitVO = orderService.orderSubmit(ordersSubmitDTO);
        return Result.success(orderSubmitVO);
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    @PutMapping("/payment")
    @ApiOperation("订单支付")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        log.info("订单支付：{}", ordersPaymentDTO);
        OrderPaymentVO orderPaymentVO = orderService.payment(ordersPaymentDTO);
        log.info("生成预支付交易单：{}", orderPaymentVO);
        orderService.paySuccess(ordersPaymentDTO.getOrderNumber());
        return Result.success(orderPaymentVO);
    }

    @ApiOperation("分页展示当前用户列表的支付订单")
    @GetMapping("/historyOrders")
    public Result<PageResult> getHistoryPaymentList(Integer page, Integer pageSize, Integer status) {
        log.info("分页展示的是第{}页，每页{}条，状态为{}的订单", page, pageSize, status);
        PageResult pageResult = orderService.getHistoryPaymentList(page, pageSize, status);
        return Result.success(pageResult);
    }

    @ApiOperation("根据id查询具体订单信息")
    @GetMapping("/orderDetail/{id}")
    public Result<OrderVO> getPaymentById(@PathVariable Long id) {
        log.info("查询的订单id是{}",id);
        OrderVO orderVO =orderService.getPaymentById(id);
        return Result.success(orderVO);
    }

    @ApiOperation("订单重复支付接口")
    @PostMapping("/repetition/{id}")
    public Result moreOnePayment(@PathVariable Long id) {
        orderService.moreOnePayment(id);
        return Result.success();
    }

    @ApiOperation("取消订单")
    @PutMapping("/cancel/{id}")
    public Result cancelPayment(@PathVariable Long id) {
        OrdersCancelDTO ordersCancelDTO = new OrdersCancelDTO();
        ordersCancelDTO.setId(id);
        orderService.cancelPayment(ordersCancelDTO);
        return Result.success();
    }

    @ApiOperation("催单")
    @GetMapping("/reminder/{id}")
    public Result reminderOrder(@PathVariable Long id) {
        orderService.reminderOrder(id);
        return Result.success();
    }

}
