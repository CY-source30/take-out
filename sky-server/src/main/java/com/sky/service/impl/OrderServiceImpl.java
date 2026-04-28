package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.webSocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private OrderDetailsMapper orderDetailsMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private WebSocketServer webSocketServer;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderSubmitVO orderSubmit(OrdersSubmitDTO ordersSubmitDTO) {

        // 首先查询 地址簿是否为空 购物车是否为空
        AddressBook addressBook = addressBookMapper.getAddressBookById(ordersSubmitDTO.getAddressBookId());
        Long userId = BaseContext.getCurrentId();
        ShoppingCart cart = new ShoppingCart();
        cart.setUserId(userId);
        List<ShoppingCart> cartList = shoppingCartMapper.getShoppingCartList(cart);
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        if (cartList == null && cartList.isEmpty()) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        // 插入一条订单表
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setNumber(UUID.randomUUID().toString());
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setUserId(userId);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayMethod(Orders.UN_PAID);
        orders.setPhone(addressBook.getPhone());
        orders.setAddress(addressBook.getDetail());
        orders.setConsignee(addressBook.getConsignee());
        orderMapper.insert(orders);

        // 插入n条订单详情表
        ArrayList<OrderDetail> orderList = new ArrayList<>();
        for (ShoppingCart shoppingCart : cartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(shoppingCart, orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderList.add(orderDetail);
        }
        orderDetailsMapper.insertBatch(orderList);

        // 插入各自表之后 就应该清空购物车
        shoppingCartMapper.deleteAll(cart);

        // 返回提交对象的VO对象
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderAmount(orders.getAmount())
                .orderNumber(orders.getNumber())
                .orderTime(orders.getOrderTime())
                .build();
    }

    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        /**
         * 订单支付
         *
         * @param ordersPaymentDTO
         * @return
         */
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getUserById(userId);

        //调用微信支付接口，生成预支付交易单
        /*JSONObject jsonObject = weChatPayUtil.pay(
                ordersPaymentDTO.getOrderNumber(), //商户订单号
                new BigDecimal(0.01), //支付金额，单位 元
                "苍穹外卖订单", //商品描述
                user.getOpenid() //微信用户的openid
        );*/
        JSONObject jsonObject = new JSONObject();

        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            throw new OrderBusinessException("该订单已支付");
        }

        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);

        HashMap<Object, Object> map = new HashMap<>();
        map.put("type",1);   // 1 表示来单提醒 2表示客户催单
        map.put("orderId",ordersDB.getId());
        map.put("content","新订单号为" + ordersDB.getNumber());

        String jsonString = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonString);
    }

    /**
     * 分页查询用户历史订单信息
     *
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PageResult getHistoryPaymentList(Integer page, Integer pageSize, Integer status) {
        // 自动设置下一条sql语句的参数
        PageHelper.startPage(page, pageSize);
        OrdersPageQueryDTO ordersPageQueryDTO = new OrdersPageQueryDTO();
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        ordersPageQueryDTO.setStatus(status);

        Page<Orders> p = orderMapper.getHistoryPaymentList(ordersPageQueryDTO);
        List<Orders> orders = p.getResult();

        // 获取所有订单ID
        List<Long> orderIds = orders.stream().map(Orders::getId).collect(Collectors.toList());
        List<OrderDetail> orderDetailList = new ArrayList<>();
        if (orderIds != null && !orderIds.isEmpty()) {
            orderDetailList = orderDetailsMapper.getDetailList(orderIds);
        }

        // 使用 Map 分组详情，按 orderId
        Map<Long, List<OrderDetail>> detailMap = orderDetailList.stream()
                .collect(Collectors.groupingBy(OrderDetail::getOrderId));

        // 构建 OrderPageVO 列表
        List<OrderVO> orderPageVOList = new ArrayList<>();
        for (Orders order : orders) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(order, orderVO);
            // 从 Map 中获取当前订单的详情列表
            orderVO.setOrderDetailList(detailMap.getOrDefault(order.getId(), new ArrayList<>()));
            orderPageVOList.add(orderVO);
        }

        return new PageResult(p.getTotal(), orderPageVOList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO getPaymentById(Long id) {
        Orders orders = orderMapper.getPaymentById(id);
        List<OrderDetail> detailList = orderDetailsMapper.getDetailList(Arrays.asList(id));
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(detailList);

        return orderVO;
    }

    @Override
    public void moreOnePayment(Long id) {
        // 首先在订单表中查询 该订单id的 具体的订单信息
        Long userId = BaseContext.getCurrentId();
        List<OrderDetail> detailList = orderDetailsMapper.getDetailList(Arrays.asList(id));

        detailList.forEach(orderDetail -> {
            // 准备构建 新购物车信息
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setName(orderDetail.getName());
            cart.setImage(orderDetail.getImage());
            cart.setDishFlavor(orderDetail.getDishFlavor());
            cart.setNumber(orderDetail.getNumber());
            cart.setAmount(orderDetail.getAmount());
            cart.setCreateTime(LocalDateTime.now());

            // 设置菜品id 或者套餐id
            if (orderDetail.getDishId() != null) {
                cart.setDishId(orderDetail.getDishId());
            } else {
                cart.setSetmealId(orderDetail.getSetmealId());
            }

            // 如果 购物车中 存在相同菜品 那么将其数量加一
            ShoppingCart exist = shoppingCartMapper.getByCondition(cart);
            if (exist != null) {
                // 存在就更新数量
                exist.setNumber(exist.getNumber() + orderDetail.getNumber());
                shoppingCartMapper.update(exist);
            } else {
                // 不存在就插入
                shoppingCartMapper.insert(cart);
            }
        });
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPayment(OrdersCancelDTO ordersCancelDTO) {
        // 1. 根据id查询订单
        Orders payment = orderMapper.getPaymentById(ordersCancelDTO.getId());

        // 2. 校验：订单是否存在
        if (payment == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 3. 校验是否是当前用户的订单
        if (!payment.getUserId().equals(BaseContext.getCurrentId())) {
            throw new OrderBusinessException("您无权操作该订单");
        }

        // 4. 状态判断
        Integer status = payment.getStatus();

        // 如果是 待接单/待支付 状态，允许取消
        if (status.equals(Orders.PENDING_PAYMENT) || status.equals(Orders.TO_BE_CONFIRMED)) {

            // 如果是已支付但待接单，模拟退款逻辑
            if (status.equals(Orders.TO_BE_CONFIRMED)) {
                payment.setPayStatus(Orders.REFUND); // 模拟设置支付状态为已退款
                log.info("订单{}已支付，执行模拟退款逻辑...", ordersCancelDTO.getId());
            }

            payment.setStatus(Orders.CANCELLED);
            payment.setCancelReason(ordersCancelDTO.getCancelReason());
            payment.setCancelTime(LocalDateTime.now());
            orderMapper.update(payment);

        } else if (status >= Orders.CONFIRMED) {
            // 商家已接单、派送中、已完成等状态，不允许用户直接取消
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
    }

    /*
    此处开始为 服务端 管理订单代码
    * */

    @Override
    public PageResult getOrderByCondition(OrdersPageQueryDTO ordersPageQueryDTO) {
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());

        Page p = orderMapper.getHistoryPaymentList(ordersPageQueryDTO);
        PageResult pageResult = new PageResult();
        pageResult.setTotal(p.getTotal());
        pageResult.setRecords(p.getResult());

        return pageResult;
    }

    @Override
    public OrderStatisticsVO getOrderStatistics() {
        Map<Integer, Map<String, Object>> orderMap = orderMapper.getOrderStatistics();

        Integer confirmed = getStatusNum(orderMap, Orders.CONFIRMED);
        Integer toBeConfirmed = getStatusNum(orderMap, Orders.TO_BE_CONFIRMED);
        Integer deliverInProgress = getStatusNum(orderMap, Orders.DELIVERY_IN_PROGRESS);

        return OrderStatisticsVO.builder()
                .confirmed(confirmed)
                .toBeConfirmed(toBeConfirmed)
                .deliveryInProgress(deliverInProgress)
                .build();
    }

    @Override
    public void completeOrder(Long id) {
        Orders payment = orderMapper.getPaymentById(id);
        Orders order = Orders.builder()
                .id(id)
                .status(Orders.COMPLETED)
                .deliveryTime(LocalDateTime.now()).build();
        orderMapper.update(order);
    }

    @Override
    public void cancelOrder(OrdersCancelDTO ordersCancelDTO) {
        Orders orderById = orderMapper.getPaymentById(ordersCancelDTO.getId());
        Orders order = Orders.builder()
                .id(ordersCancelDTO.getId())
                .status(Orders.CANCELLED)
                .cancelReason(ordersCancelDTO.getCancelReason())
                .cancelTime(LocalDateTime.now())
                .build();
        orderMapper.update(order);
    }

    @Override
    public void rejectOrder(OrdersRejectionDTO ordersRejectionDTO) {
        Orders order = Orders.builder()
                .id(ordersRejectionDTO.getId())
                .status(Orders.CANCELLED)
                .cancelReason(ordersRejectionDTO.getRejectionReason())
                .cancelTime(LocalDateTime.now())
                .build();
        orderMapper.update(order);
    }

    @Override
    public void confirmOrder(OrdersConfirmDTO ordersConfirmDTO) {
        Orders order = Orders.builder().id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED)
                .build();
        orderMapper.update(order);
    }

    @Override
    public void deliveryOrder(Long id) {
        Orders order = Orders.builder()
                .id(id)
                .status(Orders.DELIVERY_IN_PROGRESS)
                .build();
        orderMapper.update(order);
    }

    @Override
    public void reminderOrder(Long id) {
        Orders order = orderMapper.getPaymentById(id);
        if (order == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        HashMap<Object, Object> map = new HashMap<>();
        map.put("type",2);     // 1表示来单提醒 2表示客户催单
        map.put("orderId",order.getId());
        map.put("content",order.getNumber()+"订单开始催单了");

        String jsonString = JSON.toJSONString(map);
        // 通过webSocketServer发送所有信息给所有的客户端
        webSocketServer.sendToAllClient(jsonString);
    }

    private Integer getStatusNum(Map<Integer, Map<String, Object>> orderMap, Integer status) {
        if (orderMap == null || orderMap.isEmpty()) {
            return 0;
        }
        Map<String, Object> map = orderMap.get(status);
        if (map == null || map.isEmpty()) {
            return 0;
        }
        Object num = map.get("num");
        return Integer.valueOf(num.toString());
    }


}
