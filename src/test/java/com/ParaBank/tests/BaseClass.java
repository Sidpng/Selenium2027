package com.ParaBank.tests;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

public class BaseClass {

	WebDriver driver;

	@BeforeSuite
	void setup() {
		driver = new ChromeDriver();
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

	@AfterSuite()
	void tearDown() {
		driver.quit();
	}
}
