package com.example.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.example.utils.ConfigReader;
import com.example.utils.NetworkLog;

public final class DriverFactory {
    // One driver per thread, so tests can run in parallel
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private static final ThreadLocal<NetworkLog> NETWORK = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void start() {
        String browser = ConfigReader.get("browser").toLowerCase();
        boolean headless = Boolean.parseBoolean(ConfigReader.get("headless"));
        WebDriver driver = switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new");
                options.enableBiDi();
                yield new ChromeDriver(options);
            }
            case "brave" -> {
                // Brave is Chromium-based, so ChromeDriver drives it
                ChromeOptions options = new ChromeOptions();
                options.setBinary(ConfigReader.get("braveBinary",
                        System.getenv("LOCALAPPDATA")
                                + "\\BraveSoftware\\Brave-Browser\\Application\\brave.exe"));
                if (headless) options.addArguments("--headless=new");
                options.enableBiDi();
                yield new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                options.enableBiDi();
                yield new EdgeDriver(options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("-headless");
                options.enableBiDi();
                yield new FirefoxDriver(options);
            }
            default -> throw new IllegalArgumentException("Unknown browser: " + browser);
        };
        driver.manage().window().maximize();
        DRIVER.set(driver);
        // Start listening before the first page load
        NETWORK.set(new NetworkLog(driver));
    }

    public static WebDriver get() {
        return DRIVER.get();
    }

    public static NetworkLog network() {
        return NETWORK.get();
    }

    public static void quit() {
        if (NETWORK.get() != null) {
            NETWORK.get().close();
            NETWORK.remove();
        }
        if (DRIVER.get() != null) {
            DRIVER.get().quit();
            DRIVER.remove();
        }
    }
}
