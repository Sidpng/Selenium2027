package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.ParaBank.base.BasePage;

/** The Account Services menu on the left. Every page behind the login has it, so they all extend this. */
public abstract class MenuPage extends BasePage {

	private final By openAccountLink = menuLink("Open New Account");
	private final By accountsOverviewLink = menuLink("Accounts Overview");
	private final By transferFundsLink = menuLink("Transfer Funds");
	private final By findTransactionsLink = menuLink("Find Transactions");
	private final By logoutLink = menuLink("Log Out");
	private final By welcomeMessage = By.cssSelector("#leftPanel p.smallText");

	/** Creating a page object waits for that page's title, so a test can never act on the previous page. */
	protected MenuPage(WebDriver driver, String title) {
		super(driver);
		wait.until(ExpectedConditions.titleContains(title));
	}

	/** Looks only inside the left menu: the home page has other links with the same text. */
	private static By menuLink(String text) {
		return By.xpath("//div[@id='leftPanel']//a[text()='" + text + "']");
	}

	public OpenAccountPage openOpenAccount() {
		click(openAccountLink);
		return new OpenAccountPage(driver);
	}

	public AccountsOverviewPage openAccountsOverview() {
		click(accountsOverviewLink);
		return new AccountsOverviewPage(driver);
	}

	public TransferFundsPage openTransferFunds() {
		click(transferFundsLink);
		return new TransferFundsPage(driver);
	}

	public FindTransactionsPage openFindTransactions() {
		click(findTransactionsLink);
		return new FindTransactionsPage(driver);
	}

	public LoginPage logout() {
		click(logoutLink);
		return new LoginPage(driver);
	}

	public String getWelcomeMessage() {
		return getText(welcomeMessage);
	}
}
