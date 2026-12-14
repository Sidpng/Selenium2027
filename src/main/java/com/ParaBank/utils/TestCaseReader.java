package com.ParaBank.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

/** Loads every test case from the Excel workbook once, so tests can ask for one by its ID. */
public class TestCaseReader {

	private static final String WORKBOOK = "/testcases/ParaBank_TestCases.xlsx";
	private static final Map<String, TestCase> TEST_CASES = load();

	public static TestCase find(String id) {
		TestCase testCase = TEST_CASES.get(id);
		if (testCase == null) {
			throw new IllegalArgumentException("No test case with ID '" + id + "' in " + WORKBOOK);
		}
		return testCase;
	}

	private static Map<String, TestCase> load() {
		Map<String, TestCase> testCases = new HashMap<>();
		DataFormatter formatter = new DataFormatter();

		try (InputStream file = TestCaseReader.class.getResourceAsStream(WORKBOOK);
				Workbook workbook = WorkbookFactory.create(file)) {

			for (Sheet sheet : workbook) {
				Row header = sheet.getRow(0);

				for (int r = 1; r <= sheet.getLastRowNum(); r++) {
					Row row = sheet.getRow(r);
					if (row == null || formatter.formatCellValue(row.getCell(0)).isBlank()) {
						continue;
					}
					Map<String, String> cells = new HashMap<>();
					for (int c = 0; c < header.getLastCellNum(); c++) {
						cells.put(formatter.formatCellValue(header.getCell(c)), formatter.formatCellValue(row.getCell(c)));
					}
					TestCase testCase = new TestCase(sheet.getSheetName(), cells);
					testCases.put(testCase.id(), testCase);
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + WORKBOOK, e);
		}
		return testCases;
	}
}
