package ai;

import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LocatorStorage {

    private static final String FILE_PATH = "locators.json";
    private static JSONObject cache = new JSONObject();

    static {
        load();
    }

    private static void load() {
        try {
            Path path = Paths.get(FILE_PATH);
            if (Files.exists(path)) {
                String content = new String(Files.readAllBytes(path));
                cache = new JSONObject(content);
                System.out.println("Loaded " + cache.length() + " locators from cache");
            }
        } catch (Exception e) {
            System.out.println("Failed to load locators cache: " + e.getMessage());
            cache = new JSONObject();
        }
    }

    public static String get(String description) {
        return cache.has(description) ? cache.getString(description) : null;
    }

    public static void save(String description, String xpath) {
        cache.put(description, xpath);
        try {
            Files.write(Paths.get(FILE_PATH), cache.toString(2).getBytes());
            System.out.println("Saved locator to cache: " + description + " -> " + xpath);
        } catch (IOException e) {
            System.out.println("Failed to save locator: " + e.getMessage());
        }
    }
}