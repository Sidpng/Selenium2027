package com.ParaBank.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.ParaBank.pages.AccountsOverviewPage;
import com.ParaBank.pages.FindTransactionsPage;
import com.ParaBank.pages.TransferFundsPage;

/** Edge cases outside the planned feature tests. Add quick one-off checks here. */
public class AdhocTest extends BaseClass {

	@Test(description = "TC_ADH_01", groups = { "adhoc" })
	public void transferSmallestAmount() {
		TransferFundsPage transferPage = loginAsCustomer().openTransferFunds();
		List<String> accounts = transferPage.getAccounts();
		transferPage.transfer(testCase.get("Amount"), accounts.getFirst(), accounts.getLast());

		Assert.assertEquals(transferPage.getResultTitle(), testCase.get("Expected Text"));
		Assert.assertEquals(transferPage.getResultAmount(), "$" + testCase.get("Amount"));
	}

	@Test(description = "TC_ADH_02", groups = { "adhoc" })
	public void findTransactionsWithLettersAsAmount() {
		FindTransactionsPage findPage = loginAsCustomer().openFindTransactions();
		findPage.findByAmount(testCase.get("Amount"));

		Assert.assertEquals(findPage.getAmountError(), testCase.get("Expected Text"));
	}

	@Test(description = "TC_ADH_03", groups = { "adhoc" })
	public void accountsPageIsProtectedAfterLogout() {
		AccountsOverviewPage overview = loginAsCustomer();
		String accountsUrl = driver.getCurrentUrl();
		loginPage = overview.logout();
		Assert.assertTrue(loginPage.isLoginFormShown(), "The login form is shown after logout");

		driver.get(accountsUrl);

		Assert.assertTrue(loginPage.isLoginFormShown(), "The customer has to log in again");
		Assert.assertFalse(driver.getTitle().contains("Accounts Overview"), "Page title: " + driver.getTitle());
	}
}
