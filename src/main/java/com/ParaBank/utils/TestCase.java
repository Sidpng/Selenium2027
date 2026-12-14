package com.ParaBank.utils;

import java.util.Map;

/** One row of the test case workbook: the sheet it came from and its cells by column name. */
public record TestCase(String scenario, Map<String, String> cells) {

	public String get(String column) {
		if (!cells.containsKey(column)) {
			throw new IllegalArgumentException("No such column in the test case sheet: " + column);
		}
		return cells.get(column);
	}

	public String id() {
		return get("TC ID");
	}

	public String title() {
		return get("Title");
	}
}
