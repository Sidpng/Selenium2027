package com.ParaBank.report;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class TestListener implements ITestListener {
    private static final ExtentReports REPORT = new ExtentReports();
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    static {
        ExtentSparkReporter spark = new ExtentSparkReporter("reports/index.html");
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Test Execution Report");
        spark.config().setReportName("Test Execution Report");
        spark.config().setCss("td { word-break: break-word; vertical-align: top; }");
        REPORT.attachReporter(spark);
        REPORT.setSystemInfo("Operating system", System.getProperty("os.name"));
    }

    @Override
    public void onTestStart(ITestResult result) {
        Object[] args = result.getParameters();
        // Show only the first value (the username), never the password
        String label = args.length == 0 ? "" : " - user: " + args[0];
        TEST.set(REPORT.createTest(result.getMethod().getMethodName() + label));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        describe(result);
        TEST.get().pass(MarkupHelper.createLabel("PASSED", ExtentColor.GREEN));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        describe(result);
        TEST.get().fail(MarkupHelper.createLabel("FAILED", ExtentColor.RED));
        TEST.get().fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().skip(MarkupHelper.createLabel("SKIPPED", ExtentColor.AMBER));
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        REPORT.flush();
    }

    /** Runs before @AfterMethod, so the browser is still open. */
    private void describe(ITestResult result) {
        if (!(result.getInstance() instanceof Reportable test) || test.driver() == null) {
            return;
        }
        WebDriver driver = test.driver();
        Capabilities browser = ((RemoteWebDriver) driver).getCapabilities();
        Object[] args = result.getParameters();
        String expected = args.length > 2 ? String.valueOf(args[2]) : "-";
        List<NetworkLog.Entry> requests = test.network().entries();
        String opened = requests.stream().filter(NetworkLog.Entry::pageRequest).map(NetworkLog.Entry::url)
                .findFirst().orElse("-");

        TEST.get().info(MarkupHelper.createTable(new String[][] {
                { "<b>Expected result</b>", escape(expected) },
                { "<b>URL opened</b>", escape(shorten(opened)) },
                { "<b>URL at end of test</b>", escape(shorten(driver.getCurrentUrl())) },
                { "<b>Page title</b>", escape(driver.getTitle()) },
                { "<b>Browser engine</b>", escape(browser.getBrowserName() + " " + browser.getBrowserVersion()) },
                { "<b>Duration</b>", (result.getEndMillis() - result.getStartMillis()) + " ms" },
                { "<b>Requests sent</b>", requests.size() + " (" + requests.stream()
                        .filter(r -> r.status() == 0 || r.status() >= 400).count() + " failed)" } }));

        requestTable(requests);
        headerDetails(requests);

        String shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        TEST.get().info("Screen at end of test",
                MediaEntityBuilder.createScreenCaptureFromBase64String(shot).build());
    }

    private void requestTable(List<NetworkLog.Entry> requests) {
        if (requests.isEmpty()) {
            TEST.get().warning("No network requests were captured");
            return;
        }
        String[][] rows = new String[requests.size() + 1][];
        rows[0] = new String[] { "<b>Method</b>", "<b>URL</b>", "<b>Outcome</b>", "<b>Content type</b>",
                "<b>Time</b>" };
        for (int i = 0; i < requests.size(); i++) {
            NetworkLog.Entry r = requests.get(i);
            rows[i + 1] = new String[] { escape(r.method()), escape(shorten(r.url())), outcome(r),
                    escape(r.type()), r.millis() + " ms" };
        }
        TEST.get().info(MarkupHelper.createTable(rows));
    }

    /** Headers are listed for page loads and for anything that failed. */
    private void headerDetails(List<NetworkLog.Entry> requests) {
        for (NetworkLog.Entry r : requests) {
            if (r.pageRequest() || r.status() == 0 || r.status() >= 400) {
                TEST.get().info("<details><summary><b>Headers: " + escape(r.method() + " " + shorten(r.url()))
                        + "</b></summary><p><b>Request headers</b></p>" + list(r.requestHeaders())
                        + "<p><b>Response headers</b></p>" + list(r.responseHeaders()) + "</details>");
            }
        }
    }

    private static String outcome(NetworkLog.Entry r) {
        String colour;
        String text = r.status() + " " + r.statusText();
        if (r.status() == 0) {
            colour = "#c62828";
            text = "No response: " + r.error();
        } else if (r.status() >= 400) {
            colour = "#c62828";
        } else if (r.status() >= 300) {
            colour = "#b26a00";
        } else {
            colour = "#2e7d32";
        }
        return "<span style='color:" + colour + ";font-weight:bold'>" + escape(text) + "</span>";
    }

    private static String list(Map<String, String> headers) {
        StringBuilder html = new StringBuilder("<ul>");
        headers.forEach((name, value) -> html.append("<li>").append(escape(name)).append(": ")
                .append(escape(value)).append("</li>"));
        return html.append("</ul>").toString();
    }

    private static String shorten(String url) {
        // The session id in the address is not for readers of the report
        url = url.replaceAll(";jsessionid=[^?#]*", "");
        return url.length() > 120 ? url.substring(0, 117) + "..." : url;
    }

    /** The report renders HTML, and these values come from the site under test. */
    private static String escape(String value) {
        return value == null ? ""
                : value.replaceAll(";jsessionid=[^?#\\s\"']*", "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;")
                        .replace("\"", "&quot;");
    }
}
