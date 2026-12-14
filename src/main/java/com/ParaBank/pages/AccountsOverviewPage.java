package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** First page after login: the list of the customer's accounts. */
public class AccountsOverviewPage extends MenuPage {

	private final By accountLinks = By.cssSelector("#accountTable tbody a");

	public AccountsOverviewPage(WebDriver driver) {
		super(driver, "Accounts Overview");
	}

	/** The account numbers load a moment after the page does, so this waits for the first one. */
	public boolean hasAccounts() {
		return isShown(accountLinks);
	}

	public AccountActivityPage openAccount(String accountNumber) {
		click(By.linkText(accountNumber));
		return new AccountActivityPage(driver);
	}
}
