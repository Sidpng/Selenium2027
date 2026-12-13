package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.example.base.BasePage;

public class ProductsPage extends BasePage {
    private final By title = By.className("title");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public String title() {
        return text(title);
    }
}
