package com.ParaBank.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.ParaBank.pages.AccountsOverviewPage;

public class LoginTest extends BaseClass {

	@Test(description = "TC_LOGIN_01", groups = { "smoke", "sanity", "login" })
	public void validLogin() {
		AccountsOverviewPage overview = loginPage.login(testCase.get("Username"), testCase.get("Password"));

		Assert.assertTrue(overview.hasAccounts(), "The accounts list is shown");
		Assert.assertEquals(overview.getWelcomeMessage(), testCase.get("Expected Text"));
		Assert.assertTrue(driver.getTitle().contains("Accounts Overview"), "Page title: " + driver.getTitle());
	}

	@Test(description = "TC_LOGIN_02", groups = { "sanity", "login" })
	public void invalidLogin() {
		loginPage.login(testCase.get("Username"), testCase.get("Password"));

		Assert.assertEquals(loginPage.getErrorMessage(), testCase.get("Expected Text"));
	}

	@Test(description = "TC_LOGIN_03", groups = { "login" })
	public void blankUsernameAndPassword() {
		loginPage.login(testCase.get("Username"), testCase.get("Password"));

		Assert.assertEquals(loginPage.getErrorMessage(), testCase.get("Expected Text"));
	}

	@Test(description = "TC_LOGIN_04", groups = { "login" })
	public void blankPassword() {
		loginPage.login(testCase.get("Username"), testCase.get("Password"));

		Assert.assertEquals(loginPage.getErrorMessage(), testCase.get("Expected Text"));
	}

	@Test(description = "TC_LOGIN_05", groups = { "smoke", "sanity", "login" })
	public void logout() {
		AccountsOverviewPage overview = loginPage.login(testCase.get("Username"), testCase.get("Password"));
		loginPage = overview.logout();

		Assert.assertTrue(loginPage.isLoginFormShown(), "The login form is shown after logout");
	}
}
