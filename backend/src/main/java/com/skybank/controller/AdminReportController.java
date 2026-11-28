package com.skybank.controller;

import com.skybank.model.dto.ReportDTO;
import com.skybank.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@Slf4j
public class AdminReportController {

    private final ReportService reportService;

    /**
     * Generate an Excel report with the top‑10 accounts by transaction volume.
     * The file is streamed directly to the HTTP response.
     */
    @GetMapping(value = "/top-accounts-excel", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public void exportTopAccountsExcel(HttpServletResponse response) throws IOException {
        List<ReportDTO.AccountSummary> data = reportService.getTopAccounts(10);
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Top 10 Accounts");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Rank");
            header.createCell(1).setCellValue("Account ID");
            header.createCell(2).setCellValue("Total Volume");
            for (int i = 0; i < data.size(); i++) {
                ReportDTO.AccountSummary av = data.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(av.getAccountId());
                row.createCell(2).setCellValue(av.getBalance().doubleValue());
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=top-10-accounts.xlsx");
            wb.write(response.getOutputStream());
        }
    }

    /**
     * Simple CSV export for failed transactions grouped by reason.
     * (CSV is easy to open in Excel; PDF can be added later.)
     */
    @GetMapping(value = "/failed-transactions-csv", produces = "text/csv")
    public void exportFailedTransactionsCsv(HttpServletResponse response) throws IOException {
        List<ReportDTO.FailureReasonSummary> data = reportService.getFailedByReason();
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=failed-transactions.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("Reason,Count\n");
        for (ReportDTO.FailureReasonSummary frc : data) {
            sb.append(frc.getReason()).append(',').append(frc.getCount()).append('\n');
        }
        response.getWriter().write(sb.toString());
    }
}
