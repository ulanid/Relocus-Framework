package ai;

import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import util.PropertyReader;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import static driver.DriverProvider.getDriver;

public class OllamaService {

    private static final String API_URL = "http://localhost:11434/api/generate";
    private static final String PRIMARY_MODEL = "llama3";
    private static final String FALLBACK_MODEL = "phi3";
    private static final boolean USE_AI =
            Boolean.parseBoolean(PropertyReader.getProperty("use_ai"));

    private static long totalAiTime = 0;
    private static int fixedLocators = 0;

    private static final List<ContextRule> CONTEXT_RULES = List.of(
            new ContextRule("registration form",   "//form[contains(@class,'auth_form') or contains(@class,'registrater_main')]"),
            new ContextRule("form",                "//form"),
            new ContextRule("login",               "//form"),
            new ContextRule("registration",        "//form"),
            new ContextRule("navbar-icons-desktop","//div[contains(@class,'navbar-icons-desktop')]"),
            new ContextRule("logs out",            "//div[contains(@class,'navbar-icons-desktop')]"),
            new ContextRule("logout",              "//div[contains(@class,'navbar-icons-desktop')]"),
            new ContextRule("logout button",       "//div[contains(@class,'navbar-icons-desktop')]"),
            new ContextRule("desktop navbar",      "//div[contains(@class,'navbar-icons-desktop')]"),
            new ContextRule("field-value",         "//div[contains(@class,'profile_info')]"),
            new ContextRule("profile_info",        "//div[contains(@class,'profile_info')]"),
            new ContextRule("userinfo",            "//div[contains(@class,'userinfo_main')]"),
            new ContextRule("profile page",        "//div[contains(@class,'userinfo_main')]"),
            new ContextRule("profile",             "//div[contains(@class,'userinfo_main')]"),
            new ContextRule("email address",       "//div[contains(@class,'userinfo_main')]"),
            new ContextRule("draggable-item-card", "//aside[contains(@class,'side-panel')]"),
            new ContextRule("side panel",          "//aside[contains(@class,'side-panel')]"),
            new ContextRule("question item",       "//div[contains(@class,'question-item')]"),
            new ContextRule("question text",       "//div[contains(@class,'question-item')]"),
            new ContextRule("yes answer",          "//div[contains(@class,'question-item')]"),
            new ContextRule("no answer",           "//div[contains(@class,'question-item')]"),
            new ContextRule("test title",          "//div[contains(@class,'main-content')]"),
            new ContextRule("test-skill",          "//div[contains(@class,'skills-card-container')]"),
            new ContextRule("skill-selector",      "//div[contains(@class,'skills-card-container')]"),
            new ContextRule("navbar",              "//nav"),
            new ContextRule("nav",                 "//nav"),
            new ContextRule("admin",               "//div[contains(@class,'admin') or contains(@id,'admin')]"),
            new ContextRule("modal",               "//div[contains(@class,'modal') or @role='dialog']"),
            new ContextRule("characteristic",      "//div[contains(@class,'admin') or @id='add_characteristic']"),
            new ContextRule("constructor",         "//div[contains(@class,'main-content')]"),
            new ContextRule("feedback",            "//div[contains(@class,'feedback-container')]"),
            new ContextRule("test-feedback",       "//div[contains(@class,'feedback-container')]"),
            new ContextRule("submit-feedback",     "//div[contains(@class,'feedback-container')]"),
            new ContextRule("feedback-container",  "//div[contains(@class,'feedback-container')]"),
            new ContextRule("searchbar",           "//div[contains(@class,'testcards_main')]"),
            new ContextRule("begin-test-btn",      "//div[contains(@class,'cards_wrapper')]"),
            new ContextRule("desc-begin-btn",      "//div[contains(@class,'modal-footer')]"),
            new ContextRule("finish-test-btn",     "//div[contains(@class,'submit-container')]"),
            new ContextRule("yes-answer-btn",      "//div[contains(@class,'yes-no-buttons')]"),
            new ContextRule("card",                "//div[contains(@class,'card')]")
    );

    private record ContextRule(String keyword, String containerXpath) {}

    public static WebElement findElement(String description) {
        return findElement(description, getDriver().getPageSource());
    }

    public static WebElement findElementInContext(String description) {
        WebDriver driver = getDriver();
        String aiDescription = extractAiDescription(description);
        String lowerDesc = aiDescription.toLowerCase();

        for (ContextRule rule : CONTEXT_RULES) {
            if (lowerDesc.contains(rule.keyword())) {
                try {
                    WebElement container = driver.findElement(By.xpath(rule.containerXpath()));
                    String contextHtml = container.getAttribute("outerHTML");
                    return findElement(description, contextHtml);
                } catch (Exception e) {
                    // container not found, continue to next rule
                }
            }
        }

        return findElement(description, driver.getPageSource());
    }

    public static WebElement findNavElement(String description) {
        try {
            String navHtml = getDriver().findElement(
                    By.xpath("//nav")
            ).getAttribute("outerHTML");
            return findElement(description, navHtml);
        } catch (Exception e) {
            return findElement(description);
        }
    }

    public static WebElement findElement(String description, String customHtml) {
        WebDriver driver = getDriver();
        String aiDescription = extractAiDescription(description);

        String xpath = LocatorStorage.get(description);
        if (xpath != null) {
            System.out.println("[Locator Recovery] Loading from cache: " + aiDescription);
            try {
                WebElement element = driver.findElement(By.xpath(xpath));
                System.out.println("[Locator Recovery] Restored from cache: " + aiDescription);
                return element;
            } catch (Exception e) {
                System.out.println("[Locator Recovery] Cache invalid, regenerating: " + aiDescription);
            }
        }

        if (!USE_AI) {
            throw new RuntimeException("AI is disabled. Element not found for: " + description);
        }

        System.out.println("[Locator Recovery] Analyzing page for: " + aiDescription);

        long start = System.currentTimeMillis();
        String html = prepareHtml(customHtml);
        String generatedXpath = callModel(PRIMARY_MODEL, aiDescription, html);

        if (generatedXpath == null) {
            generatedXpath = callModel(FALLBACK_MODEL, aiDescription, html);
        }

        long elapsed = System.currentTimeMillis() - start;
        totalAiTime += elapsed;

        if (generatedXpath == null) {
            throw new RuntimeException("Locator recovery failed for: " + description);
        }

        try {
            WebElement element = driver.findElement(By.xpath(generatedXpath));
            System.out.println("[Locator Recovery] Successfully recovered via AI: " + aiDescription + " (" + elapsed + " ms)");
            fixedLocators++;
            LocatorStorage.save(description, generatedXpath);
            return element;
        } catch (org.openqa.selenium.InvalidSelectorException | org.openqa.selenium.NoSuchElementException e) {
            long retryStart = System.currentTimeMillis();
            generatedXpath = callModel(PRIMARY_MODEL, aiDescription, html);

            if (generatedXpath == null) {
                generatedXpath = callModel(FALLBACK_MODEL, aiDescription, html);
            }

            long retryElapsed = System.currentTimeMillis() - retryStart;
            totalAiTime += retryElapsed;

            if (generatedXpath == null) {
                throw new RuntimeException("Locator recovery failed after retry for: " + description);
            }

            try {
                WebElement element = driver.findElement(By.xpath(generatedXpath));
                System.out.println("[Locator Recovery] Successfully recovered via AI (retry): " + aiDescription + " (" + (elapsed + retryElapsed) + " ms)");
                fixedLocators++;
                LocatorStorage.save(description, generatedXpath);
                return element;
            } catch (Exception ex) {
                throw new RuntimeException("Locator recovery failed after retry: " + generatedXpath);
            }
        }
    }

    public static void printStats() {
        if (!USE_AI) return;
        System.out.println("========== LOCATOR RECOVERY STATS ==========");
        System.out.println("Recovered locators: " + fixedLocators);
        System.out.println("Total recovery time: " + totalAiTime + " ms (" + (totalAiTime / 1000) + " s)");
        System.out.println("============================================");
    }

    public static String generateLocator(String description, String html) {
        if (!USE_AI) {
            throw new RuntimeException("AI is disabled. Cannot generate locator for: " + description);
        }

        String prepared = prepareHtml(html);
        String xpath = callModel(PRIMARY_MODEL, description, prepared);

        if (xpath == null) {
            xpath = callModel(FALLBACK_MODEL, description, prepared);
        }

        if (xpath == null) {
            throw new RuntimeException("Locator generation failed for: " + description);
        }

        return xpath;
    }

    public static String extractAiDescription(String description) {
        if (description == null) return "";
        int bracketIndex = description.indexOf("[");
        if (bracketIndex != -1) {
            return description.substring(0, bracketIndex).trim();
        }
        return description.trim();
    }

    private static String prepareHtml(String html) {
        String prepared = html
                .replace("\"", "'")
                .replace("\n", " ")
                .replace("\r", " ")
                .replace("\t", " ")
                .replaceAll("style='[^']*'", "")
                .replaceAll("<script[^>]*>.*?</script>", "")
                .replaceAll("<style[^>]*>.*?</style>", "")
                .replaceAll("\\s{2,}", " ");
        return prepared.substring(0, Math.min(prepared.length(), 8000));
    }

    private static String callModel(String model, String description, String html) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(60000);
            conn.setDoOutput(true);

            String prompt = "You are XPath generator. "
                    + "Return ONLY one XPath. No text. No explanation. "
                    + "Start with //. "
                    + "IMPORTANT: correct XPath syntax for class check is contains(@class,'value') NOT @class contains('value'). "
                    + "IMPORTANT: correct XPath syntax for text is normalize-space() NOT normalize-space(@class) contains. "
                    + "IMPORTANT: examples of CORRECT syntax: //input[@data-testid='x'] or //input[contains(@class,'y')] or //div[normalize-space()='z']. "
                    + "IMPORTANT: Always return xpath pointing to the element itself, never to child nodes like /option or /text(). "
                    + "IMPORTANT: If multiple similar elements exist, prefer the one inside navbar-icons-desktop div. "
                    + "Element: " + description
                    + ". HTML: " + html;

            prompt = prompt
                    .replace("\"", "'")
                    .replace("\n", " ")
                    .replace("\r", " ");

            JSONObject json = new JSONObject();
            json.put("model", model);
            json.put("prompt", prompt);
            json.put("stream", false);

            OutputStream os = conn.getOutputStream();
            os.write(json.toString().getBytes());
            os.flush();
            os.close();

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            JSONObject obj = new JSONObject(response.toString());
            String aiText = obj.getString("response");
            return extractXpath(aiText);

        } catch (Exception e) {
            return null;
        }
    }

    private static String extractXpath(String text) {
        if (text == null) return null;

        text = text
                .replace("```", "")
                .replace("\\n", " ")
                .replace("\\", "")
                .trim();

        int start = text.indexOf("//");
        if (start == -1) return null;

        String xpath = text.substring(start).trim();
        xpath = xpath.replace("`", "").trim();

        int spaceIndex = xpath.indexOf(" ");
        if (spaceIndex != -1) {
            String candidate = xpath.substring(0, spaceIndex).trim();
            if (isBalanced(candidate)) {
                xpath = candidate;
            } else {
                xpath = extractBalanced(xpath);
            }
        }

        if (!xpath.startsWith("//") || xpath.length() > 200) return null;

        if (xpath.contains("@class contains") ||
                xpath.contains("normalize-space(@class) contains") ||
                xpath.contains("@class='contains") ||
                xpath.contains("@@class") ||
                xpath.endsWith("/option") ||
                xpath.contains("/option[") ||
                xpath.endsWith("/text()") ||
                xpath.endsWith("/normalize-space()") ||
                xpath.matches(".*/@[a-zA-Z].*")) {
            return null;
        }

        return xpath;
    }

    private static boolean isBalanced(String xpath) {
        int count = 0;
        for (char c : xpath.toCharArray()) {
            if (c == '[') count++;
            if (c == ']') count--;
            if (count < 0) return false;
        }
        return count == 0;
    }

    private static String extractBalanced(String xpath) {
        for (int i = 1; i <= xpath.length(); i++) {
            String candidate = xpath.substring(0, i).trim();
            if (isBalanced(candidate) && (i == xpath.length() || xpath.charAt(i) == ' ' || xpath.charAt(i) == '\n')) {
                return candidate;
            }
        }
        return xpath.split(" ")[0];
    }
}