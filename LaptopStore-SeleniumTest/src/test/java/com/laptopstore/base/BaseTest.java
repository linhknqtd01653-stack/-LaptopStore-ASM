package com.laptopstore.base;

import com.laptopstore.utils.ExtentManager;
import com.laptopstore.utils.ExtentTestExtension;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Map;

/**
 * Lớp cơ sở cho toàn bộ Selenium Test: quản lý HTTP Server tĩnh (nếu chưa cấu hình base.url),
 * khởi tạo/đóng ChromeDriver, WebDriverWait và reset LocalStorage giữa các test.
 */
@ExtendWith(ExtentTestExtension.class)
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();
    private static HttpServer embeddedServer;
    protected static String baseUrl;

    protected WebDriver driver;
    protected WebDriverWait wait;

    private static final Map<String, String> MIME_TYPES = Map.of(
            ".html", "text/html; charset=UTF-8",
            ".css", "text/css; charset=UTF-8",
            ".js", "application/javascript; charset=UTF-8",
            ".svg", "image/svg+xml",
            ".png", "image/png",
            ".jpg", "image/jpeg",
            ".json", "application/json; charset=UTF-8"
    );

    @BeforeAll
    static void startEmbeddedServerIfNeeded() throws IOException {
        String configuredUrl = System.getProperty("base.url");
        if (configuredUrl != null && !configuredUrl.isBlank()) {
            baseUrl = configuredUrl.replaceAll("/+$", "");
            return;
        }
        if (embeddedServer == null) {
            Path websiteRoot = resolveWebsiteDir();
            embeddedServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            embeddedServer.createContext("/", new StaticFileHandler(websiteRoot));
            embeddedServer.start();
            int port = embeddedServer.getAddress().getPort();
            baseUrl = "http://127.0.0.1:" + port;
        }
    }

    @AfterAll
    static void stopEmbeddedServer() {
        if (embeddedServer != null) {
            embeddedServer.stop(0);
            embeddedServer = null;
        }
        ExtentManager.flushReports();
    }

    @BeforeEach
    void setUpBrowser() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--incognito",
                "--window-size=1440,900",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--remote-allow-origins=*"
        );
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false
        ));

        driver = new ChromeDriver(options);
        DRIVER_HOLDER.set(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Đưa trạng thái Website về mặc định (7 sản phẩm mẫu, 2 tài khoản mẫu, giỏ rỗng)
        driver.get(baseUrl + "/index.html");
        ((JavascriptExecutor) driver).executeScript(
                "localStorage.clear(); if (window.LaptopStoreStorage) { window.LaptopStoreStorage.initSeedData(); }"
        );
    }

    @AfterEach
    void tearDownBrowser() {
        if (driver != null) {
            driver.quit();
        }
        DRIVER_HOLDER.remove();
    }

    public static WebDriver getActiveDriver() {
        return DRIVER_HOLDER.get();
    }

    protected void navigateTo(String relativePath) {
        String cleanPath = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        driver.get(baseUrl + cleanPath);
    }

    private static Path resolveWebsiteDir() {
        String custom = System.getProperty("website.dir");
        if (custom != null && !custom.isBlank()) {
            return Paths.get(custom).toAbsolutePath().normalize();
        }
        return Paths.get("..", "Website").toAbsolutePath().normalize();
    }

    private static class StaticFileHandler implements HttpHandler {
        private final Path root;

        StaticFileHandler(Path root) {
            this.root = root;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String rawPath = exchange.getRequestURI().getPath();
            String relPath = ("/".equals(rawPath) || rawPath.isEmpty()) ? "index.html" : rawPath.substring(1);
            Path resolved = root.resolve(relPath).normalize();

            if (!resolved.startsWith(root) || !Files.exists(resolved) || Files.isDirectory(resolved)) {
                byte[] notFound = "404 Not Found".getBytes();
                exchange.sendResponseHeaders(404, notFound.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound);
                }
                return;
            }

            String fileName = resolved.getFileName().toString().toLowerCase();
            String contentType = MIME_TYPES.entrySet().stream()
                    .filter(e -> fileName.endsWith(e.getKey()))
                    .map(Map.Entry::getValue)
                    .findFirst()
                    .orElse("application/octet-stream");

            byte[] content = Files.readAllBytes(resolved);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        }
    }
}
