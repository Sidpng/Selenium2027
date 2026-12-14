# ParaBank Selenium Framework

Automated tests for the [ParaBank](https://parabank.parasoft.com/parabank/index.htm) demo bank.

Java 21, Selenium 4.55.0, TestNG 7.12.0, Maven, Apache POI (Excel), Extent Reports.

## Run the tests

In Eclipse: right-click `testng.xml`, or any file in `suites`, and choose **Run As > TestNG Suite**.

With Maven (keep the quotes, PowerShell needs them):

| What | Command |
|---|---|
| Everything | `mvn test` |
| Smoke | `mvn test "-Dsuite=suites/smoke.xml"` |
| Sanity | `mvn test "-Dsuite=suites/sanity.xml"` |
| Login feature | `mvn test "-Dsuite=suites/login.xml"` |
| Transactions feature | `mvn test "-Dsuite=suites/transactions.xml"` |
| Open account feature | `mvn test "-Dsuite=suites/accounts.xml"` |
| End to end | `mvn test "-Dsuite=suites/e2e.xml"` |
| Adhoc | `mvn test "-Dsuite=suites/adhoc.xml"` |

Add `"-Dheadless=true"` to run without a browser window, or `"-Dbrowser=edge"` to change browser.
The defaults are in `src/test/resources/config.properties`.

`mvn clean` is not needed. Run while Eclipse is open, it deletes files Eclipse is using and can leave a
red mark on `pom.xml`. To clear that, right-click the project and choose **Maven > Update Project**.

## Test cases

`src/test/resources/testcases/ParaBank_TestCases.xlsx` has one sheet per scenario.

| Scenario | Test class | Cases |
|---|---|---|
| Login | `LoginTest` | 5 |
| Transactions | `TransactionTest` | 4 |
| OpenAccount | `OpenAccountTest` | 2 |
| EndToEnd | `EndToEndTest` | 1 |
| Adhoc | `AdhocTest` | 3 |

Each `@Test` has its test case ID as the description. `BaseClass` uses it to find the row, and the
test reads its data and expected text from there.

The **Groups** column is for people to read. The groups that decide what runs are in the `@Test`
annotation, so change both together.

## Reports

Every run gets its own folder, with one HTML report per scenario:

```
reports/2026/12-December/12-15-2026/Smoke_14-05-30/
    Login_12-15-2026.html
    Transactions_12-15-2026.html
    OpenAccount_12-15-2026.html
    videos/TC_LOGIN_01.mp4 ...
```

Each test in a report has its steps, result, a screenshot of the last page and a video of the run.
To share a report, send the whole run folder, because the videos are separate files.

Videos need [ffmpeg](https://ffmpeg.org) 8.1 or newer on Windows and a visible browser. Only the browser window is
recorded. Without ffmpeg the tests still run and the report says why there is no video. Use
`"-Dvideo=false"` to turn them off.

Reports stay on your computer; Git ignores them. They need an internet connection to show their styling.

## Project layout

```
src/main/java/com/ParaBank
    base      DriverFactory (starts the browser), BasePage (clicks, typing and waits)
    pages     one class per ParaBank page: its locators and actions
    utils     ConfigReader, TestCase, TestCaseReader (Excel)
src/test/java/com/ParaBank
    tests     BaseClass (opens and closes the browser) and the test classes
    reports   ReportManager, TestListener, VideoRecorder
src/test/resources
    config.properties, testcases/ParaBank_TestCases.xlsx
suites        one TestNG suite per group
testng.xml    all tests
```

## Good to know

- ParaBank is a public demo site and everyone shares the `john` login. Data can change or be reset at any time.
- Red `SLF4J` and `Log4j API` lines at the start of a run are harmless: the libraries are saying no log file is set up.
