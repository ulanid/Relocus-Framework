package ui;

import ai.OllamaService;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import static driver.DriverProvider.getDriver;

public class TestListener implements ITestListener, IInvokedMethodListener {

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        IInvokedMethodListener.super.afterInvocation(method, testResult);
        makeDOMAttachment();
        makeScreenShot();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        OllamaService.printStats();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        OllamaService.printStats();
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