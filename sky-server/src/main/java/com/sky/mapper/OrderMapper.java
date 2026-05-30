package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrderTurnoverCountDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    /**
     * 插入订单
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 查询用户历史支付订单
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> getHistoryPaymentList(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查看具体账单信息
     * @param id
     * @return
     */
    Orders getPaymentById(Long id);

    /**
     * @MapKey 是指定 sql查询的结果是以status为key值
     * @return
     */
    @MapKey("status")
    Map<Integer,Map<String,Object>> getOrderStatistics();

    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getPaymentOverTime(Integer status, LocalDateTime orderTime);

    List<OrderTurnoverCountDTO> getNewUserCountBatch(LocalDate begin, LocalDate end);

    List<OrderTurnoverCountDTO> getOrderCountBatch(@Param("beginTime") LocalDateTime beginTime,
                                                   @Param("endTime") LocalDateTime endTime);

    List<OrderTurnoverCountDTO> getValidOrderCountBatch(@Param("beginTime") LocalDateTime beginTime,
                                                        @Param("endTime") LocalDateTime endTime,
                                                        @Param("status") Integer status);

    List<GoodsSalesDTO> getSalesTop10(@Param("beginTime") LocalDateTime beginTime,
                                      @Param("endTime") LocalDateTime endTime,
                                      @Param("status") Integer status);

    Integer countByTime(@Param("beginTime") LocalDateTime beginTime,
                        @Param("endTime") LocalDateTime endTime);

    Integer countByTimeAndStatus(@Param("beginTime") LocalDateTime beginTime,
                                 @Param("endTime") LocalDateTime endTime,
                                 @Param("status") Integer status);

    Double sumAmountByTimeAndStatus(@Param("beginTime") LocalDateTime beginTime,
                                    @Param("endTime") LocalDateTime endTime,
                                    @Param("status") Integer status);
}
