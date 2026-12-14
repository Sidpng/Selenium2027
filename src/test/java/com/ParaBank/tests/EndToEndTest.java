package com.ParaBank.tests;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.ParaBank.pages.AccountActivityPage;
import com.ParaBank.pages.OpenAccountPage;
import com.ParaBank.pages.TransferFundsPage;

public class EndToEndTest extends BaseClass {

	private static final BigDecimal OPENING_DEPOSIT = new BigDecimal("100.00");

	@Test(description = "TC_E2E_01", groups = { "e2e" })
	public void openAccountTransferAndVerify() {
		String amount = testCase.get("Amount");

		OpenAccountPage openPage = loginAsCustomer().openOpenAccount();
		openPage.openNewAccount(testCase.get("Account Type"));
		Assert.assertEquals(openPage.getResultTitle(), "Account Opened!");
		String newAccount = openPage.getNewAccountNumber();

		TransferFundsPage transferPage = openPage.openTransferFunds();
		String existingAccount = transferPage.getAccounts().getFirst();
		transferPage.transfer(amount, existingAccount, newAccount);
		Assert.assertEquals(transferPage.getResultTitle(), "Transfer Complete!");

		AccountActivityPage activity = transferPage.openAccountsOverview().openAccount(newAccount);
		Assert.assertEquals(activity.getTransactions().countCredits(testCase.get("Expected Text"), "$" + amount), 1,
				"The new account received the transfer once");
		// BigDecimal, not double: money needs exact decimals
		Assert.assertEquals(activity.getBalance(), "$" + OPENING_DEPOSIT.add(new BigDecimal(amount)));

		loginPage = activity.logout();
		Assert.assertTrue(loginPage.isLoginFormShown(), "The login form is shown after logout");
	}
}
