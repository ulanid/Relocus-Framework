package po.mvp;

import ai.OllamaService;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.CustomElement;
import util.Decorator;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class HomePO {

    public HomePO() {
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.xpath("//body")));
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//wrong"
            //"//*[@id=\"root\"]/div[1]/nav/div/div[3]/a")
    )
    private CustomElement logOutButtonVisible;

    @FindBy(xpath = "//wrong"
            //"//*[@id=\"root\"]/div[4]/div[1]/div/div/div[2]/div/div/div/div[3]/div/span")
    )
    private CustomElement myEmailVisible;

    public HomePO verifyLogOutButton() {
        System.out.println("CURRENT URL: " + getDriver().getCurrentUrl());
        try {
            logOutButtonVisible.waitForVisible();
            System.out.println("Logout button found");
        } catch (Exception ignored) {
            System.out.println("Logout locator failed.");
            OllamaService.findElement("anchor link with text Вийти in navigation navbar");
            System.out.println("Logout button found");
        }
        return this;
    }

    public HomePO verifyMyEmail() {
        try {
            myEmailVisible.waitForVisible();
            System.out.println("Email element found");
        } catch (Exception ignored) {
            System.out.println("Email locator failed.");
            WebElement el = OllamaService.findElement("span with class infotext containing email address");
            new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOf(el));
            System.out.println("Email element found");
        }
        return this;
    }
}