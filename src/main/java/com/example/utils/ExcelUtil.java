package com.example.utils;

import java.io.IOException;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public final class ExcelUtil {
    private ExcelUtil() {
    }

    /** Returns every row below the header row as text. */
    public static Object[][] read(String resource, String sheetName) {
        try (InputStream in = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream(resource);
             Workbook book = WorkbookFactory.create(in)) {
            Sheet sheet = book.getSheet(sheetName);
            int rows = sheet.getLastRowNum();
            int cols = sheet.getRow(0).getLastCellNum();
            Object[][] data = new Object[rows][cols];
            DataFormatter formatter = new DataFormatter();
            for (int r = 1; r <= rows; r++) {
                Row row = sheet.getRow(r);
                for (int c = 0; c < cols; c++) {
                    data[r - 1][c] = row == null ? "" : formatter.formatCellValue(row.getCell(c));
                }
            }
            return data;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resource, e);
        }
    }
}
