package com.ParaBank.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.ParaBank.pages.AccountActivityPage;
import com.ParaBank.pages.OpenAccountPage;

public class OpenAccountTest extends BaseClass {

	@Test(description = "TC_ACC_01", groups = { "smoke", "sanity", "accounts" })
	public void openSavingsAccount() {
		OpenAccountPage openPage = loginAsCustomer().openOpenAccount();
		openPage.openNewAccount(testCase.get("Account Type"));

		Assert.assertEquals(openPage.getResultTitle(), testCase.get("Expected Text"));
		String accountNumber = openPage.getNewAccountNumber();
		Assert.assertTrue(accountNumber.matches("\\d+"), "New account number: " + accountNumber);
	}

	@Test(description = "TC_ACC_02", groups = { "accounts" })
	public void newCheckingAccountDetails() {
		OpenAccountPage openPage = loginAsCustomer().openOpenAccount();
		openPage.openNewAccount(testCase.get("Account Type"));
		Assert.assertEquals(openPage.getResultTitle(), testCase.get("Expected Text"));

		AccountActivityPage activity = openPage.openNewAccountDetails();

		Assert.assertEquals(activity.getAccountType(), testCase.get("Account Type"));
		Assert.assertEquals(activity.getBalance(), "$" + testCase.get("Amount"));
	}
}
