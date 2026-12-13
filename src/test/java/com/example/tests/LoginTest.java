package com.example.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.example.base.BaseTest;
import com.example.driver.DriverFactory;
import com.example.pages.LoginPage;
import com.example.pages.ProductsPage;
import com.example.utils.ExcelUtil;

public class LoginTest extends BaseTest {

    @DataProvider(name = "logins")
    public Object[][] logins() {
        return ExcelUtil.read("testdata/LoginData.xlsx", "Login");
    }

    @Test(dataProvider = "logins")
    public void login(String username, String password, String expected) {
        LoginPage loginPage = new LoginPage(DriverFactory.get());
        loginPage.login(username, password);

        if (expected.equals("success")) {
            Assert.assertEquals(new ProductsPage(DriverFactory.get()).title(), "Products");
        } else {
            Assert.assertTrue(loginPage.errorMessage().contains(expected));
        }
    }
}
