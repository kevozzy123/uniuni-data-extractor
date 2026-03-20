package com.fangyi;

import com.fangyi.dto.TransitReportDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelExporter {

    private static final String[] COLUMN_HEADERS = {
            "Request ID", "Request No", "Original Warehouse", "Destination Warehouse",
            "Creation Time", "Seal Code", "Loaded Bundles", "Loaded Shipments",
            "Unloaded Bundles", "Unloaded Shipments", "Closed Time", "Status", "Error Message"
    };

    private static final int[] COLUMN_WIDTHS = {
            15, 20, 20, 20, 25, 20, 15, 15, 15, 15, 25, 15, 30
    };

    private static final DateTimeFormatter DATE_DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void exportToExcel(List<TransitReportDto> reports, String filePath) throws IOException {
        if (reports == null || reports.isEmpty()) {
            System.out.println("No data to export");
            return;
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Transit Reports");

            // Create styles
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);
            CellStyle wrapStyle = createWrapStyle(workbook);

            // Create header row
            createHeaderRow(sheet, headerStyle);

            // Create data rows
            createDataRows(sheet, reports, dateStyle, wrapStyle);

            // Auto-size columns
            for (int i = 0; i < COLUMN_HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
                // Ensure minimum width
                if (sheet.getColumnWidth(i) < COLUMN_WIDTHS[i] * 256) {
                    sheet.setColumnWidth(i, COLUMN_WIDTHS[i] * 256);
                }
            }

            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
                System.out.println("✅ Excel file created successfully: " + filePath);
                System.out.println("   Total records exported: " + reports.size());
            }
        }
    }

    private static void createHeaderRow(Sheet sheet, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < COLUMN_HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(COLUMN_HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private static void createDataRows(Sheet sheet, List<TransitReportDto> reports,
                                       CellStyle dateStyle, CellStyle wrapStyle) {
        int rowNum = 1;
        for (TransitReportDto report : reports) {
            Row row = sheet.createRow(rowNum++);

            // Request ID (0)
            row.createCell(0).setCellValue(
                    report.getRequestId() != null ? report.getRequestId() : 0);

            // Request No (1)
            row.createCell(1).setCellValue(
                    report.getRequestNo() != null ? report.getRequestNo() : "");

            // Original Warehouse (2)
            row.createCell(2).setCellValue(
                    report.getOriginalWhs() != null ? report.getOriginalWhs() : "");

            // Destination Warehouse (3)
            row.createCell(3).setCellValue(
                    report.getDestWhs() != null ? report.getDestWhs() : "");

            // Creation Time (4) - formatted date
            Cell creationTimeCell = row.createCell(4);
            if (report.getCreationTime() != null) {
                creationTimeCell.setCellValue(formatInstant(report.getCreationTime()));
                creationTimeCell.setCellStyle(dateStyle);
            } else {
                creationTimeCell.setCellValue("");
            }

            // Seal Code (5)
            row.createCell(5).setCellValue(
                    report.getSealCode() != null ? report.getSealCode() : "");

            // Loaded Bundles (6)
            row.createCell(6).setCellValue(parseLongSafely(report.getLoadedBundles()));
            // Loaded Shipments (7)
            row.createCell(7).setCellValue(parseLongSafely(report.getLoadedShipments()));

            // Unloaded Bundles (8)
            row.createCell(8).setCellValue(parseLongSafely(report.getUnloadedBundles()));

            // Unloaded Shipments (9)
            row.createCell(9).setCellValue(parseLongSafely(report.getUnloadedShipments()));

            // Closed Time (10) - formatted date
            Cell closedTimeCell = row.createCell(10);
            if (report.getClosedTime() != null) {
                closedTimeCell.setCellValue(formatInstant(report.getClosedTime()));
                closedTimeCell.setCellStyle(dateStyle);
            } else {
                closedTimeCell.setCellValue("");
            }

            // Status (11)
            Cell statusCell = row.createCell(11);
            statusCell.setCellValue(report.getStatus() != null ? report.getStatus() : "");
            if ("ERROR".equals(report.getStatus())) {
                statusCell.setCellStyle(createErrorStyle(sheet.getWorkbook()));
            } else if ("SUCCESS".equals(report.getStatus())) {
                statusCell.setCellStyle(createSuccessStyle(sheet.getWorkbook()));
            }

            // Error Message (12)
            Cell errorCell = row.createCell(12);
            errorCell.setCellValue(report.getErrorMessage() != null ? report.getErrorMessage() : "");
            if (report.getErrorMessage() != null && !report.getErrorMessage().isEmpty()) {
                errorCell.setCellStyle(wrapStyle);
            }
        }
    }

    private static String formatInstant(Instant instant) {
        if (instant == null) return "";
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
                .format(DATE_DISPLAY_FORMAT);
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        CreationHelper createHelper = workbook.getCreationHelper();
        style.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private static CellStyle createWrapStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        return style;
    }

    private static CellStyle createErrorStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setColor(IndexedColors.RED.getIndex());
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private static CellStyle createSuccessStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setColor(IndexedColors.GREEN.getIndex());
        style.setFont(font);
        return style;
    }

    /**
     * Overloaded method with default filename based on current timestamp
     */
    public static void exportToExcel(List<TransitReportDto> reports) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "transit_report_" + timestamp + ".xlsx";
        exportToExcel(reports, filename);
    }

    private static long parseLongSafely(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}