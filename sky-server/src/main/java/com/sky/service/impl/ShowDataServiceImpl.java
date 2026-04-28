package com.sky.service.impl;

import com.sky.dto.OrderTurnoverCountDTO;
import com.sky.dto.UserCountDTO;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ShowDataService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ShowDataServiceImpl implements ShowDataService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;

    @Override
    public UserReportVO getUserData(LocalDate begin, LocalDate end) {
        // 1. 准备日期列表 (用于保证返回的数据顺序和天数完整)
        List<LocalDate> dateList = new ArrayList<>();
        for (LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)) {
            dateList.add(d);
        }

        // 2. 一次性查出范围内所有有新增的用户数据
        List<UserCountDTO> dtoList = userMapper.getNewUserCountBatch(begin, end);

        // 3. 将 List 转为 Map，方便后续快速查找 (Key: 日期, Value: 新增人数)
        Map<LocalDate, Integer> newUserMap = dtoList.stream()
                .collect(Collectors.toMap(UserCountDTO::getReportDate,
                        UserCountDTO::getUserCount));

        // 4. 获取统计开始前的基础总人数 (用于计算累计总量)
        Integer totalUserBefore = userMapper.getUserCountBefore(begin);
        int currentTotal = (totalUserBefore == null) ? 0 : totalUserBefore;

        // 5. 按照日期列表，填充数据
        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            int todayNew = newUserMap.getOrDefault(date, 0); // 当天没数据就补0
            newUserList.add(todayNew);

            currentTotal += todayNew; // 累加得到当天截止的总人数
            totalUserList.add(currentTotal);
        }

        // 6. 拼装成前端需要的字符串格式
        return UserReportVO.builder()
                .dateList(StringUtil.join(dateList.toArray(), ","))
                .newUserList(StringUtil.join(newUserList.toArray(), ","))
                .totalUserList(StringUtil.join(totalUserList.toArray(), ","))
                .build();
    }

    @Override
    public TurnoverReportVO getTurnoverData(LocalDate begin, LocalDate end) {
        // 1. 准备日期列表 (用于保证返回的数据顺序和天数完整)
        List<LocalDate> dateList = new ArrayList<>();
        for (LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)) {
            dateList.add(d);
        }
        // 2.准备营业额统计
        // 2. 一次性查出范围内所有有新增的用户数据
        List<OrderTurnoverCountDTO> dtoList = orderMapper.getNewUserCountBatch(begin, end);

        // 3. 将 List 转为 Map，方便后续快速查找 (Key: 日期, Value: 新增人数)
        Map<LocalDate, Integer> newUserMap = dtoList.stream()
                .collect(Collectors.toMap(OrderTurnoverCountDTO::getReportDate,
                        OrderTurnoverCountDTO::getTurnoverCount));

        ArrayList<Object> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            turnoverList.add(newUserMap.getOrDefault(date, 0));  // 当天没数据 就补零
        }

        return TurnoverReportVO.builder()
                .dateList(StringUtil.join(dateList.toArray(),","))
                .turnoverList(StringUtil.join(turnoverList.toArray(),","))
                .build();
    }
}