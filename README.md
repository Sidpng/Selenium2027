# Selenium Hybrid POM Framework

UI test automation with Java 21, Selenium 4.55.0, TestNG 7.12.0 and Maven.

## What is in it

- Page Object Model (`pages`, `base`)
- Data-driven login tests read from Excel (Apache POI)
- Brave, Chrome, Edge and Firefox, with one driver per thread
- ExtentReports HTML report with URLs, request outcomes, headers and screenshots (captured with WebDriver BiDi)
- GitHub Actions workflow that runs the tests on push and daily
- ParaBank practice code in `src/test/java/com/ParaBank`

The login tests run against https://www.saucedemo.com.

## Run

```
mvn -B clean test
mvn -B clean test -Dheadless=true -Dbrowser=chrome
```

Settings are in `src/test/resources/config.properties`. Use `-Dkey=value` to override one for a single run.

The report is written to `reports/index.html`.
