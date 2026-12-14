package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The Date / Transaction / Debit / Credit table. Account Activity and Find Transactions both show it. */
public class TransactionTable {

	private static final String ROWS = "//table[@id='transactionTable']/tbody/tr";

	private final WebDriver driver;

	public TransactionTable(WebDriver driver) {
		this.driver = driver;
	}

	public int countAll() {
		return count(ROWS);
	}

	/** Money that left the account. Amounts look like $25.50. */
	public int countDebits(String description, String amount) {
		return count(ROWS + "[normalize-space(td[2])='" + description + "' and td[3]='" + amount + "']");
	}

	/** Money that came into the account. */
	public int countCredits(String description, String amount) {
		return count(ROWS + "[normalize-space(td[2])='" + description + "' and td[4]='" + amount + "']");
	}

	public int countWithAmount(String amount) {
		return count(ROWS + "[td[3]='" + amount + "' or td[4]='" + amount + "']");
	}

	private int count(String xpath) {
		return driver.findElements(By.xpath(xpath)).size();
	}
}
