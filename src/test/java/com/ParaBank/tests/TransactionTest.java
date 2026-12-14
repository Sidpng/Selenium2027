package com.ParaBank.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.ParaBank.pages.FindTransactionsPage;
import com.ParaBank.pages.TransactionTable;
import com.ParaBank.pages.TransferFundsPage;

public class TransactionTest extends BaseClass {

	@Test(description = "TC_TXN_01", groups = { "smoke", "sanity", "transactions" })
	public void transferBetweenAccounts() {
		TransferFundsPage transferPage = loginAsCustomer().openTransferFunds();
		List<String> accounts = transferPage.getAccounts();
		String from = accounts.getFirst();
		String to = accounts.getLast();
		transferPage.transfer(testCase.get("Amount"), from, to);

		Assert.assertEquals(transferPage.getResultTitle(), testCase.get("Expected Text"));
		Assert.assertEquals(transferPage.getResultAmount(), "$" + testCase.get("Amount"));
		Assert.assertEquals(transferPage.getResultFromAccount(), from);
		Assert.assertEquals(transferPage.getResultToAccount(), to);
	}

	@Test(description = "TC_TXN_02", groups = { "sanity", "transactions" })
	public void transferAppearsInAccountActivity() {
		String amount = testCase.get("Amount");
		String description = testCase.get("Expected Text");

		TransferFundsPage transferPage = loginAsCustomer().openTransferFunds();
		List<String> accounts = transferPage.getAccounts();
		String from = accounts.getFirst();
		String to = accounts.getLast();

		// Earlier runs may have left the same transfer here, so compare the count before and after
		int before = transferPage.openAccountsOverview().openAccount(from)
				.getTransactions().countDebits(description, "$" + amount);

		transferPage.openTransferFunds().transfer(amount, from, to);
		Assert.assertEquals(transferPage.getResultTitle(), "Transfer Complete!");

		int after = transferPage.openAccountsOverview().openAccount(from)
				.getTransactions().countDebits(description, "$" + amount);

		Assert.assertTrue(after > before, "A new '" + description + "' row for $" + amount + " is in account " + from
				+ " (before: " + before + ", after: " + after + ")");
	}

	@Test(description = "TC_TXN_03", groups = { "transactions" })
	public void findTransferByAmount() {
		String amount = testCase.get("Amount");

		TransferFundsPage transferPage = loginAsCustomer().openTransferFunds();
		List<String> accounts = transferPage.getAccounts();
		String from = accounts.getFirst();
		transferPage.transfer(amount, from, accounts.getLast());
		Assert.assertEquals(transferPage.getResultTitle(), "Transfer Complete!");

		FindTransactionsPage findPage = transferPage.openFindTransactions();
		findPage.selectAccount(from);
		findPage.findByAmount(amount);
		TransactionTable results = findPage.getResults();

		Assert.assertTrue(results.countDebits(testCase.get("Expected Text"), "$" + amount) > 0,
				"The transfer of $" + amount + " is in the results");
		Assert.assertEquals(results.countWithAmount("$" + amount), results.countAll(),
				"Every result has the amount that was searched for");
	}

	@Test(description = "TC_TXN_04", groups = { "transactions" })
	public void transferWithBlankAmount() {
		TransferFundsPage transferPage = loginAsCustomer().openTransferFunds();
		List<String> accounts = transferPage.getAccounts();
		transferPage.transfer(testCase.get("Amount"), accounts.getFirst(), accounts.getLast());

		Assert.assertEquals(transferPage.getErrorTitle(), testCase.get("Expected Text"));
	}
}
