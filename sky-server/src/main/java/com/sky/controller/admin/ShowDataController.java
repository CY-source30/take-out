package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ShowDataService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@Slf4j
@RequestMapping("/admin/report")
@Api(tags = "Admin report")
public class ShowDataController {

    @Autowired
    private ShowDataService showDataService;

    @ApiOperation("User statistics")
    @GetMapping("/userStatistics")
    public Result<UserReportVO> getUserData(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        UserReportVO userData = showDataService.getUserData(begin, end);
        return Result.success(userData);
    }

    @GetMapping("/turnoverStatistics")
    @ApiOperation("Turnover statistics")
    public Result<TurnoverReportVO> getTurnoverDate(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                                    @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        TurnoverReportVO turnoverReportVO = showDataService.getTurnoverData(begin, end);
        return Result.success(turnoverReportVO);
    }

    @GetMapping("/ordersStatistics")
    @ApiOperation("Order statistics")
    public Result<OrderReportVO> getOrderDate(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                              @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        OrderReportVO orderReportVO = showDataService.getOrderData(begin, end);
        return Result.success(orderReportVO);
    }

    @GetMapping("/top10")
    @ApiOperation("Sales top 10")
    public Result<SalesTop10ReportVO> getSalesTop10(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                                    @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        SalesTop10ReportVO salesTop10ReportVO = showDataService.getSalesTop10(begin, end);
        return Result.success(salesTop10ReportVO);
    }

    @GetMapping("/todayData")
    @ApiOperation("Today business data")
    public Result<BusinessDataVO> getTodayData() {
        return Result.success(getTodayBusinessData());
    }

    private BusinessDataVO getTodayBusinessData() {
        LocalDate today = LocalDate.now();
        LocalDateTime begin = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        return showDataService.getBusinessData(begin, end);
    }

    @GetMapping("/export")
    @ApiOperation("Export business data")
    public void export(HttpServletResponse response) {
        showDataService.exportBusinessData(response);
    }
}
