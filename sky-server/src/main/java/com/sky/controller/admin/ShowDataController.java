package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ShowDataService;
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

import java.time.LocalDate;

@RestController
@Slf4j
@RequestMapping("/admin/report")
@Api(tags = "后台数据展示接口")
public class ShowDataController {

    @Autowired
    private ShowDataService showDataService;

    @ApiOperation("用户统计接口")
    @GetMapping("/userStatistics")
    public Result getUserData(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                              @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        UserReportVO userData = showDataService.getUserData(begin, end);
        return Result.success(userData);
    }

    @GetMapping("/turnoverStatistics")
    @ApiOperation("营业额统计接口")
    public Result getTurnoverDate(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
                                  @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        TurnoverReportVO turnoverReportVO = showDataService.getTurnoverData(begin, end);
        return Result.success(turnoverReportVO);
    }
}

    //TODO：订单接口
/*    @GetMapping("/ordersStatistics")
    @ApiOperation("订单信息统计接口")
    public Result getOrderDate(@DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin ,
                                  @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        TurnoverReportVO turnoverReportVO = showDataService.getOrderData(begin,end);
        return Result.success(turnoverReportVO);
    }
}*/
