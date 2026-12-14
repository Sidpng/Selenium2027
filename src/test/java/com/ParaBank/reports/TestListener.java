package com.ParaBank.reports;

import java.io.IOException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.ParaBank.tests.BaseClass;
import com.ParaBank.utils.ConfigReader;
import com.ParaBank.utils.TestCase;
import com.ParaBank.utils.TestCaseReader;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.MarkupHelper;

/** TestNG calls these methods as tests run; each one writes to the scenario's report. */
public class TestListener implements ISuiteListener, ITestListener {

	private ExtentTest reportEntry;

	@Override
	public void onStart(ISuite suite) {
		ReportManager.startRun(suite.getName());
	}

	@Override
	public void onFinish(ISuite suite) {
		VideoRecorder.waitUntilSaved();
		ReportManager.finishRun();
	}

	@Override
	public void onTestStart(ITestResult result) {
		TestCase testCase = TestCaseReader.find(result.getMethod().getDescription());

		reportEntry = ReportManager.getReport(testCase.scenario())
				.createTest(testCase.id() + " - " + testCase.title())
				.assignCategory(result.getMethod().getGroups())
				.assignDevice(ConfigReader.get("browser"));

		reportEntry.info(MarkupHelper.createTable(new String[][] {
				{ "Preconditions", testCase.get("Preconditions") },
				{ "Steps", testCase.get("Test Steps").replace("\n", "<br>") },
				{ "Expected result", testCase.get("Expected Result") },
				{ "Priority", testCase.get("Priority") } }));

		startVideo(testCase, result);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		reportEntry.pass("Passed");
		addScreenshot(Status.PASS, result);
	}

	@Override
	public void onTestFailure(ITestResult result) {
		reportEntry.fail(result.getThrowable());
		addScreenshot(Status.FAIL, result);
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		reportEntry.skip(result.getThrowable());
	}

	/** A problem with the video is noted in the report but never fails the test. */
	private void startVideo(TestCase testCase, ITestResult result) {
		boolean browserIsOpen = ((BaseClass) result.getInstance()).getDriver() != null;
		if (!VideoRecorder.isEnabled() || !browserIsOpen) {
			return;
		}
		String video = "videos/" + testCase.id() + ".mp4";
		try {
			VideoRecorder.start(ReportManager.runFolder().resolve(video));
			reportEntry.info("<video controls width='100%' src='" + video + "'></video>");
		} catch (IOException e) {
			reportEntry.warning("No video: " + e.getMessage());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/** The picture is stored inside the HTML, so a report still works after it is moved or emailed. */
	private void addScreenshot(Status status, ITestResult result) {
		WebDriver driver = ((BaseClass) result.getInstance()).getDriver();
		String image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
		reportEntry.log(status, "<img width='100%' src='data:image/png;base64," + image + "'>");
	}
}
