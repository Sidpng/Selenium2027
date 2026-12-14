package com.ParaBank.tests;

import java.lang.reflect.Method;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.ParaBank.base.DriverFactory;
import com.ParaBank.pages.AccountsOverviewPage;
import com.ParaBank.pages.LoginPage;
import com.ParaBank.reports.TestListener;
import com.ParaBank.utils.ConfigReader;
import com.ParaBank.utils.TestCase;
import com.ParaBank.utils.TestCaseReader;

/** Parent of every test class: opens a fresh browser before each test and closes it afterwards. */
@Listeners(TestListener.class)
public class BaseClass {

	protected WebDriver driver;
	protected LoginPage loginPage;
	protected TestCase testCase;

	// alwaysRun = true: without it TestNG skips this method when only some groups are run
	@BeforeMethod(alwaysRun = true)
	public void setup(Method method) {
		// The description of each @Test is its test case ID in the Excel workbook
		testCase = TestCaseReader.find(method.getAnnotation(Test.class).description());

		driver = DriverFactory.createDriver();
		loginPage = new LoginPage(driver);
		loginPage.open();
	}

	@AfterMethod(alwaysRun = true)
	public void tearDown() {
		if (driver != null) {
			driver.quit();
			driver = null;
		}
	}

	/** Lets the report listener take a screenshot. */
	public WebDriver getDriver() {
		return driver;
	}

	/** Logs in as the customer in config.properties, for tests where login is only the starting point. */
	protected AccountsOverviewPage loginAsCustomer() {
		return loginPage.login(ConfigReader.get("username"), ConfigReader.get("password"));
	}
}
