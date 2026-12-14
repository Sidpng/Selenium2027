package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Details and transactions of one account. */
public class AccountActivityPage extends MenuPage {

	private final By accountType = By.id("accountType");
	private final By balance = By.id("balance");
	private final By transactionRows = By.cssSelector("#transactionTable tbody tr");

	public AccountActivityPage(WebDriver driver) {
		super(driver, "Account Activity");
	}

	public String getAccountType() {
		return getLoadedText(accountType);
	}

	public String getBalance() {
		return getLoadedText(balance);
	}

	/** The details are blank until the page has fetched them, so wait for some text to appear. */
	private String getLoadedText(By locator) {
		wait.until(page -> !getText(locator).isBlank());
		return getText(locator);
	}

	/**
	 * Waits for the first row. "No transactions found" flashes up while the rows are still loading,
	 * so it cannot be used as a sign that the page is ready.
	 */
	public TransactionTable getTransactions() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(transactionRows));
		return new TransactionTable(driver);
	}
}
