package ui;

import ai.OllamaService;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import util.MongoProvider;
import util.PropertyReader;

import static driver.DriverProvider.getDriver;
import static driver.DriverProvider.driver;

public class TestListener implements ITestListener, IInvokedMethodListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        MongoProvider.init();
    }

    @Override
    public void onFinish(ISuite suite) {
        MongoProvider.close();
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        makeDOMAttachment();
        makeScreenShot();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (Boolean.parseBoolean(PropertyReader.getProperty("use_ai"))) {
            OllamaService.printStats();
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (Boolean.parseBoolean(PropertyReader.getProperty("use_ai"))) {
            OllamaService.printStats();
        }
    }

    @Attachment(value = "Page screen", type = "image/png")
    private byte[] makeScreenShot() {
        return ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "DOM", type = "text/plain")
    private String makeDOMAttachment() {
        return getDriver().getPageSource();
    }
}