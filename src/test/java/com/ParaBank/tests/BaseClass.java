package com.ParaBank.tests;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.ParaBank.report.NetworkLog;
import com.ParaBank.report.Reportable;
import com.ParaBank.report.TestListener;

@Listeners(TestListener.class)
public class BaseClass implements Reportable {

	WebDriver driver;
	NetworkLog network;

	@BeforeSuite
	void setup() {
		ChromeOptions options = new ChromeOptions();
		options.enableBiDi(); // lets the report see network requests
		driver = new ChromeDriver(options);
		network = new NetworkLog(driver);
	}

	@Test
	public void login() {

		driver.get("https://parabank.parasoft.com/parabank/index.htm");
		WebElement ele = driver.findElement(By.name("username"));
		ele.sendKeys("john");
		driver.findElement(By.name("password")).sendKeys("demo");
		driver.findElement(By.xpath("//input[@type='submit']")).click();
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleContains("Accounts Overview"));
		Assert.assertTrue(driver.getTitle().contains("Accounts Overview"));
		

	}

	@Override
	public WebDriver driver() {
		return driver;
	}

	@Override
	public NetworkLog network() {
		return network;
	}

	@AfterSuite()
	void tearDown() {
		network.close();
		driver.quit();
	}
}
