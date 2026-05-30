package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrderTurnoverCountDTO;
import com.sky.dto.UserCountDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ShowDataService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.util.StringUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ShowDataServiceImpl implements ShowDataService {

    private static final int EXPORT_DAYS = 30;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public UserReportVO getUserData(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = getDateList(begin, end);
        List<UserCountDTO> dtoList = userMapper.getNewUserCountBatch(begin, end);

        Map<LocalDate, Integer> newUserMap = dtoList.stream()
                .collect(Collectors.toMap(UserCountDTO::getReportDate, UserCountDTO::getUserCount));

        Integer totalUserBefore = userMapper.getUserCountBefore(begin);
        int currentTotal = totalUserBefore == null ? 0 : totalUserBefore;
        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            int todayNew = newUserMap.getOrDefault(date, 0);
            newUserList.add(todayNew);
            currentTotal += todayNew;
            totalUserList.add(currentTotal);
        }

        return UserReportVO.builder()
                .dateList(StringUtil.join(dateList.toArray(), ","))
                .newUserList(StringUtil.join(newUserList.toArray(), ","))
                .totalUserList(StringUtil.join(totalUserList.toArray(), ","))
                .build();
    }

    @Override
    public TurnoverReportVO getTurnoverData(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = getDateList(begin, end);
        List<OrderTurnoverCountDTO> dtoList = orderMapper.getNewUserCountBatch(begin, end);

        Map<LocalDate, Integer> turnoverMap = dtoList.stream()
                .collect(Collectors.toMap(OrderTurnoverCountDTO::getReportDate,
                        OrderTurnoverCountDTO::getTurnoverCount));

        List<Integer> turnoverList = dateList.stream()
                .map(date -> turnoverMap.getOrDefault(date, 0))
                .collect(Collectors.toList());

        return TurnoverReportVO.builder()
                .dateList(StringUtil.join(dateList.toArray(), ","))
                .turnoverList(StringUtil.join(turnoverList.toArray(), ","))
                .build();
    }

    @Override
    public OrderReportVO getOrderData(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = getDateList(begin, end);
        LocalDateTime beginTime = begin.atStartOfDay();
        LocalDateTime endTime = end.plusDays(1).atStartOfDay();

        List<OrderTurnoverCountDTO> orderCountDTOList = orderMapper.getOrderCountBatch(beginTime, endTime);
        List<OrderTurnoverCountDTO> validOrderCountDTOList =
                orderMapper.getValidOrderCountBatch(beginTime, endTime, Orders.COMPLETED);

        Map<LocalDate, Integer> orderCountMap = orderCountDTOList.stream()
                .collect(Collectors.toMap(OrderTurnoverCountDTO::getReportDate,
                        OrderTurnoverCountDTO::getTurnoverCount));
        Map<LocalDate, Integer> validOrderCountMap = validOrderCountDTOList.stream()
                .collect(Collectors.toMap(OrderTurnoverCountDTO::getReportDate,
                        OrderTurnoverCountDTO::getTurnoverCount));

        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
        int totalOrderCount = 0;
        int validOrderCount = 0;

        for (LocalDate date : dateList) {
            int orderCount = orderCountMap.getOrDefault(date, 0);
            int validCount = validOrderCountMap.getOrDefault(date, 0);
            orderCountList.add(orderCount);
            validOrderCountList.add(validCount);
            totalOrderCount += orderCount;
            validOrderCount += validCount;
        }

        double orderCompletionRate = totalOrderCount == 0 ? 0.0 : validOrderCount * 1.0 / totalOrderCount;

        return OrderReportVO.builder()
                .dateList(StringUtil.join(dateList.toArray(), ","))
                .orderCountList(StringUtil.join(orderCountList.toArray(), ","))
                .validOrderCountList(StringUtil.join(validOrderCountList.toArray(), ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    @Override
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = begin.atStartOfDay();
        LocalDateTime endTime = end.plusDays(1).atStartOfDay();
        List<GoodsSalesDTO> salesTop10 = orderMapper.getSalesTop10(beginTime, endTime, Orders.COMPLETED);

        List<String> nameList = salesTop10.stream()
                .map(GoodsSalesDTO::getName)
                .collect(Collectors.toList());
        List<Integer> numberList = salesTop10.stream()
                .map(GoodsSalesDTO::getNumber)
                .collect(Collectors.toList());

        return SalesTop10ReportVO.builder()
                .nameList(StringUtil.join(nameList.toArray(), ","))
                .numberList(StringUtil.join(numberList.toArray(), ","))
                .build();
    }

    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
        int totalOrderCount = defaultInt(orderMapper.countByTime(begin, end));
        int validOrderCount = defaultInt(orderMapper.countByTimeAndStatus(begin, end, Orders.COMPLETED));
        double turnover = defaultDouble(orderMapper.sumAmountByTimeAndStatus(begin, end, Orders.COMPLETED));
        int newUsers = defaultInt(userMapper.countByTime(begin, end));
        double orderCompletionRate = totalOrderCount == 0 ? 0.0 : validOrderCount * 1.0 / totalOrderCount;
        double unitPrice = validOrderCount == 0 ? 0.0 : turnover / validOrderCount;

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    @Override
    public void exportBusinessData(HttpServletResponse response) {
        LocalDate endDate = LocalDate.now();
        LocalDate beginDate = endDate.minusDays(EXPORT_DAYS - 1L);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Business Data");
            CellStyle headerStyle = createHeaderStyle(workbook);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Business Data Report");

            Row rangeRow = sheet.createRow(1);
            rangeRow.createCell(0).setCellValue("Date Range");
            rangeRow.createCell(1).setCellValue(beginDate + " to " + endDate);

            String[] headers = {"Date", "Turnover", "Valid Orders", "Completion Rate", "Unit Price", "New Users"};
            Row headerRow = sheet.createRow(3);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 4;
            for (LocalDate date = beginDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                BusinessDataVO businessData = getBusinessData(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(date.toString());
                row.createCell(1).setCellValue(defaultDouble(businessData.getTurnover()));
                row.createCell(2).setCellValue(defaultInt(businessData.getValidOrderCount()));
                row.createCell(3).setCellValue(defaultDouble(businessData.getOrderCompletionRate()));
                row.createCell(4).setCellValue(defaultDouble(businessData.getUnitPrice()));
                row.createCell(5).setCellValue(defaultInt(businessData.getNewUsers()));
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            writeWorkbook(response, workbook);
        } catch (IOException e) {
            throw new RuntimeException("Failed to export business data", e);
        }
    }

    private void writeWorkbook(HttpServletResponse response, Workbook workbook) throws IOException {
        String fileName = URLEncoder.encode("business_data.xlsx", StandardCharsets.UTF_8.name());
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        outputStream.flush();
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private List<LocalDate> getDateList(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        for (LocalDate d = begin; !d.isAfter(end); d = d.plusDays(1)) {
            dateList.add(d);
        }
        return dateList;
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private double defaultDouble(Double value) {
        return value == null ? 0.0 : value;
    }
}
