package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ShowDataService {
    UserReportVO getUserData(LocalDate begin, LocalDate end);

    TurnoverReportVO getTurnoverData(LocalDate begin, LocalDate end);

    OrderReportVO getOrderData(LocalDate begin, LocalDate end);

    SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end);

    BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end);

    void exportBusinessData(HttpServletResponse response);
}
