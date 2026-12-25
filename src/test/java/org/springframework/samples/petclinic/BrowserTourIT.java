package org.springframework.samples.petclinic;

import java.time.Duration;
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
		driver.findElement(By.linkText("Add Visit")).click();
		checkPage("Visit form", "Leo", "Description");
		By submit = By.cssSelector("button[type=submit]");
		driver.findElement(submit).click();
		checkPage("Correct the required field", "Description");
		assertTrue(driver.findElement(By.cssSelector(".has-error")).isDisplayed());
		compactView();
		driver.findElement(By.id("description")).sendKeys("Fictional checkup");
		driver.findElement(submit).click();
		checkPage("Saved visit", "George Franklin", "Leo", "Fictional checkup");
	}

	private void compactView() {
		driver.manage().window().setSize(new Dimension(412, 840));
	}

	private void checkPage(String step, String... expected) throws InterruptedException {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		wait.withMessage(step);
		for (String phrase : expected) {
			wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), phrase));
		}
		String fits = "return document.documentElement.scrollWidth <= document.documentElement.clientWidth";
		assertEquals(Boolean.TRUE, driver.executeScript(fits), step + " should fit the viewport");
		if (VISIBLE) {
			System.out.println(step);
			TimeUnit.SECONDS.sleep(2);
		}
	}

	@AfterEach
	void closeBrowser() {
		if (driver != null) {
			driver.quit();
		}
	}

}
