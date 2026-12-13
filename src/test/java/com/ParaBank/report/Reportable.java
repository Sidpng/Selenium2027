package com.ParaBank.report;

import org.openqa.selenium.WebDriver;

/** A test class implements this so the report can read its browser. */
public interface Reportable {
    WebDriver driver();

    NetworkLog network();
}
