package driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.PropertyReader;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class DriverProvider {

    public static WebDriver driver;
    private static WebDriverWait wait;

    public static WebDriver getDriver() {

        if (driver != null) {
            return driver;
        }

        String browser = PropertyReader.getProperty("browser");

        switch (browser) {

            case "chrome": {
                WebDriverManager.chromedriver().setup();

                ChromeOptions options = new ChromeOptions();

                Map<String, Object> prefs = new HashMap<>();
                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);
                prefs.put("profile.password_manager_leak_detection", false);

                options.setExperimentalOption("prefs", prefs);

                options.addArguments("--disable-notifications");
                options.addArguments("--disable-infobars");
                options.addArguments("--disable-save-password-bubble");

                driver = new ChromeDriver(options);
                break;
            }

            case "edge": {
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;
            }

            default: {
                throw new RuntimeException("Browser not supported: " + browser);
            }
        }

        driver.manage().window().maximize();
        return driver;
    }

    public static WebDriverWait getWait() {

        if (wait == null) {
            wait = new WebDriverWait(getDriver(), Duration.ofSeconds(5));
        }

        return wait;
    }
}