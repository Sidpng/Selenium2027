package com.ParaBank.base;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.ParaBank.utils.ConfigReader;

/** Starts the browser chosen in config.properties. Selenium Manager finds the driver file by itself. */
public class DriverFactory {

	public static WebDriver createDriver() {
		String browser = ConfigReader.get("browser").toLowerCase();
		boolean headless = Boolean.parseBoolean(ConfigReader.get("headless"));

		WebDriver driver = switch (browser) {
			case "chrome" -> {
				ChromeOptions options = new ChromeOptions();
				if (headless) {
					options.addArguments("--headless=new");
				}
				yield new ChromeDriver(options);
			}
			case "edge" -> {
				EdgeOptions options = new EdgeOptions();
				if (headless) {
					options.addArguments("--headless=new");
				}
				yield new EdgeDriver(options);
			}
			case "firefox" -> {
				FirefoxOptions options = new FirefoxOptions();
				if (headless) {
					options.addArguments("-headless");
				}
				yield new FirefoxDriver(options);
			}
			default -> throw new IllegalArgumentException("Unknown browser: " + browser);
		};

		if (headless) {
			driver.manage().window().setSize(new Dimension(1400, 1000));
		} else {
			driver.manage().window().maximize();
		}
		return driver;
	}
}
