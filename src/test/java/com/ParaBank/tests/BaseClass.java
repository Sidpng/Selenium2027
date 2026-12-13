package com.ParaBank.tests;

import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BaseClass {
	
	public static void main(String args[]) throws IOException{
		
			WebDriver driver = new ChromeDriver();
			driver.get("https://parabank.parasoft.com/parabank/index.htm");
			System.out.println(driver.getTitle());
			WebElement ele= driver.findElement(By.name("username"));
			ele.sendKeys("john");
			driver.findElement(By.name("password")).sendKeys("demo");
			driver.findElement(By.xpath("//input[@type='submit']")).click();
			 new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleContains("Accounts Overview"));
			driver.quit();
	}

}
