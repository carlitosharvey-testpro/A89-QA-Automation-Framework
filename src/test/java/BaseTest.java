import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

// Import necessary packages and classes for working with WebDriver,
// browser configurations, and executing automated tests using TestNG.

public class BaseTest {

    public static WebDriver driver = null;
    public static String url = null;
    public static WebDriverWait wait = null;
    public static Actions actions = null;

    private static final ThreadLocal<WebDriver> threadDriver = new ThreadLocal<>();

    @BeforeMethod
    @Parameters({"BaseURL"})
    public void setUpBrowser(String BaseURL) throws MalformedURLException {

        threadDriver.set(pickBrowser(System.getProperty("browser")));

        wait = new WebDriverWait(getDriver(),Duration.ofSeconds(10));
        actions = new Actions(getDriver());

        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        url = BaseURL;
        navigateToPage();
    }
    // This setUpBrowser() method is marked with the @BeforeMethod annotation from TestNG and executes before each test method.
    // It sets up the browser, configures it, and opens the specified baseURL. It also prints information about the browser setup to the console.

    public  void navigateToPage() {
        getDriver().get(url);
    }

    public static WebDriver getDriver() {
        return threadDriver.get();
    }
    // This getDriver() method returns the current instance of WebDriver associated with the current thread.

    @AfterMethod
    public void tearDown() {
        threadDriver.get().close();
        threadDriver.remove();
    }
    // The tearDown() method is executed after each test method (@AfterMethod),
    // and its purpose is to close the WebDriver and remove its instance from ThreadLocal.

    public WebDriver cloudBrowserSetup() throws MalformedURLException {
        String hubURL = "https://hub.lambdatest.com/wd/hub";

        ChromeOptions chromeOptions = new ChromeOptions();
        chromeOptions.setBrowserVersion("latest");
        HashMap<String, Object> ltOptions = new HashMap<>();

        ltOptions.put("user", "czar.testpro.io");
        ltOptions.put("accessKey", "YOUR_ACCESS_KEY");
        ltOptions.put("build", "Selenium 4");
        ltOptions.put("name", this.getClass().getName());
        ltOptions.put("platformName", "Windows 11");
        ltOptions.put("seCdp", true);
        ltOptions.put("selenium_version", "4.0.0");
        // TestMu AI specific capabilities
        chromeOptions.setCapability("LT:Options", ltOptions);

        return new RemoteWebDriver(new URL(hubURL), chromeOptions);
    }
    public WebDriver pickBrowser(String browser) throws MalformedURLException {
        String gridURL = "http://10.2.127.17:4444";

        switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--remote-allow-origins=*");
                return driver = new ChromeDriver(chromeOptions);

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return driver = new FirefoxDriver();

            case "microsoftedge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--remote-allow-origins=*");
                return driver = new EdgeDriver(edgeOptions);

            case "microsoftedge-jenkins":
                EdgeOptions edgeOptionsj = new EdgeOptions();
                String edgeDriverUrl = System.getenv("EDGE_WEBDRIVER_URL");

                if (edgeDriverUrl != null && !edgeDriverUrl.isBlank()) {
                    edgeOptionsj.addArguments("--headless=new");
                    return new RemoteWebDriver(URI.create(edgeDriverUrl).toURL(), edgeOptionsj);
                }

                WebDriverManager.edgedriver().setup();
                return new EdgeDriver(edgeOptionsj);

            case "grid-firefox":
                FirefoxOptions gridFirefoxOptions = new FirefoxOptions();
                return driver = new RemoteWebDriver(URI.create(gridURL).toURL(), gridFirefoxOptions);

            case "grid-edge":
                EdgeOptions gridEdgeOptions = new EdgeOptions();
                return driver = new RemoteWebDriver(URI.create(gridURL).toURL(), gridEdgeOptions);

            case "grid-chrome":
                ChromeOptions gridChromeOptions = new ChromeOptions();
                return driver = new RemoteWebDriver(URI.create(gridURL).toURL(), gridChromeOptions);

            case "cloud":
                return cloudBrowserSetup();

            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions1 = new ChromeOptions();
                chromeOptions1.addArguments("--remote-allow-origins=*");
                return driver = new ChromeDriver(chromeOptions1);
        }
    }
}
