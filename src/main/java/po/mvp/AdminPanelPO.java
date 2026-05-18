package po.mvp;

import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.AIDescription;
import util.CustomElement;
import util.Decorator;

import java.time.Duration;

import static driver.DriverProvider.getDriver;

public class AdminPanelPO {

    public AdminPanelPO() {
        PageFactory.initElements(new Decorator(getDriver()), this);
    }

    @FindBy(xpath = "//*[@id='navbarScrollingDropdown']")
    @AIDescription("a element with id adminMenuDropdown in navbar [AdminPanelPO.adminDropdown]")
    private CustomElement adminDropdown;

    @FindBy(xpath = "//a[@href='/adminpanel' and contains(@class,'dropdown-item')]")
    @AIDescription("a element with data-testid admin_panel_link and href /adminpanel inside dropdown menu [AdminPanelPO.adminPanelLink]")
    private CustomElement adminPanelLink;

    @FindBy(xpath = "//a[@href='/test_constructor' and contains(@class,'dropdown-item')]")
    @AIDescription("dropdown item link with data-testid constructor_link and text Конструктор [AdminPanelPO.constructorLink]")
    private CustomElement constructorLink;

    @FindBy(xpath = "//a[contains(@class,'navitm') and contains(text(),'Характеристики')]")
    @AIDescription("tab link with text Характеристики in admin panel left navigation [AdminPanelPO.characteristicsTab]")
    private CustomElement characteristicsTab;

    @FindBy(xpath = "//a[contains(@class,'navitm') and contains(text(),'Скіли')]")
    @AIDescription("tab link with text Скіли in admin panel left navigation [AdminPanelPO.skillsTab]")
    private CustomElement skillsTab;

    public AdminPanelPO openAdminPanel() {
        adminDropdown.click();
        adminPanelLink.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("adminpanel"));
        return this;
    }

    public CreateTestPO openConstructor() {
        adminDropdown.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//a[contains(@class,'admin-dropdown-item') or contains(@class,'dropdown-item')]")));
        constructorLink.click();
        new WebDriverWait(getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("test_constructor"));
        return new CreateTestPO();
    }

    public AddCharacteristicPO goToCharacteristics() {
        characteristicsTab.click();
        return new AddCharacteristicPO();
    }

    public AddSkillPO goToSkills() {
        skillsTab.click();
        return new AddSkillPO();
    }
}