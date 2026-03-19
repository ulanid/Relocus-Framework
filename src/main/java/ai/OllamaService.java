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

import static driver.DriverProvider.getDriver;

public class OllamaService {

    private static final String API_URL = "http://localhost:11434/api/generate";
    private static final String PRIMARY_MODEL = "llama3";
    private static final String FALLBACK_MODEL = "phi3";
    private static final boolean USE_AI =
            Boolean.parseBoolean(PropertyReader.getProperty("use_ai"));

    private static long totalAiTime = 0;
    private static int fixedLocators = 0;

    public static WebElement findElement(String description) {
        WebDriver driver = getDriver();

        if (!USE_AI) {
            System.out.println("AI is disabled.");
            throw new RuntimeException("AI is disabled. Element not found for: " + description);
        }

        System.out.println("Calling AI...");

        String xpath = LocatorStorage.get(description);
        if (xpath != null) {
            System.out.println("Using cached xpath for [" + description + "]: " + xpath);
            try {
                WebElement element = driver.findElement(By.xpath(xpath));
                System.out.println("Cached xpath found element successfully");
                return element;
            } catch (Exception e) {
                System.out.println("Cached xpath invalid, regenerating...");
            }
        }

        long start = System.currentTimeMillis();

        String html = prepareHtml(driver.getPageSource());
        String generatedXpath = callModel(PRIMARY_MODEL, description, html);

        if (generatedXpath == null) {
            System.out.println("LLaMA3 failed. Trying Phi-3...");
            generatedXpath = callModel(FALLBACK_MODEL, description, html);
        }

        long elapsed = System.currentTimeMillis() - start;
        totalAiTime += elapsed;

        System.out.println("AI time for [" + description + "]: " + elapsed + " ms");

        if (generatedXpath == null) {
            throw new RuntimeException("AI failed to generate locator for: " + description);
        }

        try {
            System.out.println("Trying AI xpath: " + generatedXpath);
            WebElement element = driver.findElement(By.xpath(generatedXpath));
            System.out.println("AI found element successfully");
            fixedLocators++;
            LocatorStorage.save(description, generatedXpath);
            return element;
        } catch (org.openqa.selenium.InvalidSelectorException e) {
            throw new RuntimeException("AI generated invalid xpath: " + generatedXpath);
        } catch (org.openqa.selenium.NoSuchElementException e) {
            throw new RuntimeException("AI xpath valid but element not found: " + generatedXpath);
        }
    }

    public static void printStats() {
        System.out.println("========== AI STATS ==========");
        System.out.println("Fixed locators: " + fixedLocators);
        System.out.println("Total AI time: " + totalAiTime + " ms (" + (totalAiTime / 1000) + " s)");
        System.out.println("==============================");
    }

    public static String generateLocator(String description, String html) {
        if (!USE_AI) {
            throw new RuntimeException("AI is disabled. Cannot generate locator for: " + description);
        }

        String prepared = prepareHtml(html);
        String xpath = callModel(PRIMARY_MODEL, description, prepared);

        if (xpath == null) {
            System.out.println("LLaMA3 failed. Trying Phi-3...");
            xpath = callModel(FALLBACK_MODEL, description, prepared);
        }

        if (xpath == null) {
            throw new RuntimeException("AI failed to generate locator for: " + description);
        }

        return xpath;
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
            System.out.println("Model " + model + " failed: " + e.getMessage());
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

        System.out.println("AI generated xpath: " + xpath);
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