package org.springframework.samples.petclinic;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = { "spring.profiles.active=demo", "spring.datasource.url=jdbc:h2:mem:browser", "database=h2",
				"spring.sql.init.mode=always" })
class BrowserTourIT {

	private static final boolean VISIBLE = Boolean.getBoolean("demo.visible");

	@LocalServerPort
	private int port;

	private ChromeDriver driver;

	@Test
	void followTheWalkthrough() throws InterruptedException {
		ChromeOptions options = new ChromeOptions();
		if (!VISIBLE) {
			options.addArguments("--headless=new");
		}
		driver = new ChromeDriver(options);
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
		driver.manage().window().setSize(new Dimension(1280, 900));
		driver.get("http://localhost:" + port + "/");
		checkPage("Clinic home", "Try a sample visit");
		driver.findElement(By.linkText("Find owners")).click();
		checkPage("Owner search", "Last name");
		driver.findElement(By.id("lastName")).sendKeys("Franklin", Keys.ENTER);
		checkPage("Owner record", "George Franklin", "Leo");
		String ownerPage = driver.getCurrentUrl();
		driver.findElement(By.linkText("Add Visit")).click();
		checkPage("Visit form", "Leo", "Description");
		By submit = By.cssSelector("button[type=submit]");
		driver.findElement(submit).click();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		var error = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".has-error")));
		assertTrue(error.isDisplayed());
		checkPage("Correct the required field", "Description");
		compactView();
		driver.findElement(By.id("description")).sendKeys("Fictional checkup");
		driver.findElement(submit).click();
		wait.until(ExpectedConditions.urlToBe(ownerPage));
		checkPage("Saved visit", "George Franklin", "Leo", "Fictional checkup");
	}

	private void compactView() {
		driver.manage().window().setSize(new Dimension(412, 840));
	}

	private void checkPage(String step, String... expected) throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		wait.withMessage(step);
		// Read every phrase from the same document during a redirect.
		String script = "return document.readyState === 'complete' && document.querySelector('main')?.innerText";
		wait.until(ignored -> showsAll(driver.executeScript(script), expected));
		String fits = "return document.documentElement.scrollWidth <= document.documentElement.clientWidth";
		assertEquals(Boolean.TRUE, driver.executeScript(fits), step + " should fit the viewport");
		if (VISIBLE) {
			System.out.println(step);
			TimeUnit.SECONDS.sleep(2);
		}
	}

	private boolean showsAll(Object value, String[] expected) {
		return value instanceof String text && Arrays.stream(expected).allMatch(text::contains);
	}

	@AfterEach
	void closeBrowser() {
		if (driver != null) {
			driver.quit();
		}
	}

}
