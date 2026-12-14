package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class FindTransactionsPage extends MenuPage {

	private final By account = By.id("accountId");
	private final By accountOptions = By.cssSelector("#accountId option");
	private final By amountBox = By.id("amount");
	private final By findByAmountButton = By.id("findByAmount");
	private final By amountError = By.id("amountError");
	private final By results = By.id("resultContainer");

	public FindTransactionsPage(WebDriver driver) {
		super(driver, "Find Transactions");
	}

	public void selectAccount(String accountNumber) {
		wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(accountOptions));
		new Select(driver.findElement(account)).selectByVisibleText(accountNumber);
	}

	public void findByAmount(String amount) {
		type(amountBox, amount);
		click(findByAmountButton);
	}

	public TransactionTable getResults() {
		wait.until(ExpectedConditions.visibilityOfElementLocated(results));
		return new TransactionTable(driver);
	}

	public String getAmountError() {
		return getText(amountError);
	}
}
