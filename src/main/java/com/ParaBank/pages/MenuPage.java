package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.ParaBank.base.BasePage;

/** The Account Services menu on the left. Every page behind the login has it, so they all extend this. */
public abstract class MenuPage extends BasePage {

	private final By accountsOverviewLink = By.linkText("Accounts Overview");
	private final By logoutLink = By.linkText("Log Out");
	private final By welcomeMessage = By.cssSelector("#leftPanel p.smallText");

	protected MenuPage(WebDriver driver) {
		super(driver);
	}

	public AccountsOverviewPage openAccountsOverview() {
		click(accountsOverviewLink);
		return new AccountsOverviewPage(driver);
	}

	public LoginPage logout() {
		click(logoutLink);
		return new LoginPage(driver);
	}

	public String getWelcomeMessage() {
		return getText(welcomeMessage);
	}
}
