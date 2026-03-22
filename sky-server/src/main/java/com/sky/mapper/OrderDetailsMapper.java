package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;
import java.util.List;

@Mapper
public interface OrderDetailsMapper {
    void insertBatch(ArrayList<OrderDetail> orderList);

    List<OrderDetail> getDetailList(List<Long> list);
}
