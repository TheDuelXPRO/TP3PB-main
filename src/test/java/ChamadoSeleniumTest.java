import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

class ChamadoSeleniumTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.get("http://localhost:8080/chamados");
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }

    @Test
    void deveCriarChamadoViaUI() {
        driver.findElement(By.linkText("Novo Chamado")).click();
        driver.findElement(By.name("titulo")).sendKeys("Teste Selenium");
        driver.findElement(By.name("descricao")).sendKeys("Descricao Selenium");
        new Select(driver.findElement(By.name("prioridade"))).selectByValue("ALTA");
        driver.findElement(By.name("clienteEmail")).sendKeys("cliente@teste.com");
        new Select(driver.findElement(By.name("status"))).selectByValue("ABERTO");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        WebElement alerta = driver.findElement(By.className("alert-success"));
        assertTrue(alerta.getText().contains("Chamado criado"));
    }
}
