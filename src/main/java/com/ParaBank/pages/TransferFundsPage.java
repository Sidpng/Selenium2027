package com.ParaBank.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class TransferFundsPage extends MenuPage {

	private final By amountBox = By.id("amount");
	private final By fromAccount = By.id("fromAccountId");
	private final By fromAccountOptions = By.cssSelector("#fromAccountId option");
	private final By toAccount = By.id("toAccountId");
	private final By transferButton = By.xpath("//input[@value='Transfer']");
	private final By resultTitle = By.cssSelector("#showResult h1");
	private final By resultAmount = By.id("amountResult");
	private final By resultFromAccount = By.id("fromAccountIdResult");
	private final By resultToAccount = By.id("toAccountIdResult");
	private final By errorTitle = By.cssSelector("#showError h1");

	public TransferFundsPage(WebDriver driver) {
		super(driver, "Transfer Funds");
	}

	/** The account numbers load a moment after the page does, so this waits for them. */
	public List<String> getAccounts() {
		return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(fromAccountOptions))
				.stream().map(WebElement::getText).toList();
	}

	public void transfer(String amount, String from, String to) {
		getAccounts();
		type(amountBox, amount);
		new Select(driver.findElement(fromAccount)).selectByVisibleText(from);
		new Select(driver.findElement(toAccount)).selectByVisibleText(to);
		click(transferButton);
	}

	public String getResultTitle() {
		return getText(resultTitle);
	}

	public String getResultAmount() {
		return getText(resultAmount);
	}

	public String getResultFromAccount() {
		return getText(resultFromAccount);
	}

	public String getResultToAccount() {
		return getText(resultToAccount);
	}

	public String getErrorTitle() {
		return getText(errorTitle);
	}
}
