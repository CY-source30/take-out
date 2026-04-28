package com.sky.service;

import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;

import java.time.LocalDate;

public interface ShowDataService {
    UserReportVO getUserData(LocalDate begin, LocalDate end);

    TurnoverReportVO getTurnoverData(LocalDate begin, LocalDate end);
}
