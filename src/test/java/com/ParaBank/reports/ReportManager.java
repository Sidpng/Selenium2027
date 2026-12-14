package com.ParaBank.reports;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Creates one HTML report per scenario (Login, Transactions, ...). Each run gets its own folder:
 * reports / 2026 / 12-December / 12-15-2026 / Smoke_14-05-30 / Login_12-15-2026.html
 */
public class ReportManager {

	private static final Map<String, ExtentReports> REPORTS = new HashMap<>();

	private static LocalDateTime startTime;
	private static String suiteName;

	public static void startRun(String suite) {
		startTime = LocalDateTime.now();
		suiteName = suite;
		REPORTS.clear();
	}

	/** Returns the scenario's report, creating it the first time it is asked for. */
	public static ExtentReports getReport(String scenario) {
		return REPORTS.computeIfAbsent(scenario, ReportManager::createReport);
	}

	/** Writes the HTML files. Nothing is on disk until this runs. */
	public static void finishRun() {
		REPORTS.values().forEach(ExtentReports::flush);
		if (!REPORTS.isEmpty()) {
			System.out.println("Reports: " + runFolder());
		}
	}

	private static ExtentReports createReport(String scenario) {
		// A file name cannot contain "/", so it uses dashes. Inside the report the date has slashes
		Path file = runFolder().resolve(scenario + "_" + format("MM-dd-yyyy") + ".html");

		ExtentSparkReporter html = new ExtentSparkReporter(file.toString());
		html.config().setDocumentTitle(scenario + " " + format("MM/dd/yyyy"));
		html.config().setReportName(scenario + " | " + format("MM/dd/yyyy"));

		ExtentReports report = new ExtentReports();
		report.attachReporter(html);
		report.setSystemInfo("Suite", suiteName);
		report.setSystemInfo("Date of execution", format("MM/dd/yyyy HH:mm:ss"));
		return report;
	}

	/** The folder for everything this run produces. */
	public static Path runFolder() {
		return Path.of("reports", format("yyyy"), format("MM-MMMM"), format("MM-dd-yyyy"),
				suiteName.replace(' ', '-') + "_" + format("HH-mm-ss")).toAbsolutePath();
	}

	private static String format(String pattern) {
		return startTime.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
	}
}
