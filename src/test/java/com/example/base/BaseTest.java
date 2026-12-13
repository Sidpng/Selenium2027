package com.example.base;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.example.driver.DriverFactory;
import com.example.utils.ConfigReader;

public abstract class BaseTest {
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.start();
        DriverFactory.get().get(ConfigReader.get("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quit();
    }
}
