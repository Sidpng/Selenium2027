package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class OpenAccountPage extends MenuPage {

	private final By accountType = By.id("type");
	private final By fromAccountOptions = By.cssSelector("#fromAccountId option");
	private final By openAccountButton = By.xpath("//input[@value='Open New Account']");
	private final By resultTitle = By.cssSelector("#openAccountResult h1");
	private final By newAccountNumber = By.id("newAccountId");

	public OpenAccountPage(WebDriver driver) {
		super(driver, "Open Account");
	}

	/** Type is CHECKING or SAVINGS. The opening deposit comes from the customer's first account. */
	public void openNewAccount(String type) {
		wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(fromAccountOptions));
		new Select(driver.findElement(accountType)).selectByVisibleText(type);
		click(openAccountButton);
	}

	public String getResultTitle() {
		return getText(resultTitle);
	}

	public String getNewAccountNumber() {
		return getText(newAccountNumber);
	}

	public AccountActivityPage openNewAccountDetails() {
		click(newAccountNumber);
		return new AccountActivityPage(driver);
	}
}
