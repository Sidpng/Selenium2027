package com.ParaBank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.ParaBank.base.BasePage;
import com.ParaBank.utils.ConfigReader;

/** Home page with the Customer Login form. */
public class LoginPage extends BasePage {

	private final By username = By.name("username");
	private final By password = By.name("password");
	private final By loginButton = By.xpath("//input[@value='Log In']");
	private final By errorMessage = By.cssSelector("#rightPanel p.error");

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public void open() {
		driver.get(ConfigReader.get("url"));
	}

	/** Fills in the form and clicks Log In, whatever the outcome. Used directly when login should fail. */
	public void submitLogin(String user, String pass) {
		type(username, user);
		type(password, pass);
		click(loginButton);
	}

	/** Logs in and waits for the Accounts Overview page. */
	public AccountsOverviewPage login(String user, String pass) {
		submitLogin(user, pass);
		return new AccountsOverviewPage(driver);
	}

	public String getErrorMessage() {
		return getText(errorMessage);
	}

	public boolean isLoginFormShown() {
		return isShown(loginButton);
	}
}
