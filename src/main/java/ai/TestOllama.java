package ai;

public class TestOllama {
    public static void main(String[] args) {
        String html = "<html><body><button>Click me</button></body></html>";
        String xpath = OllamaService.generateLocator("button with text 'Click me'", html);
        System.out.println("Generated XPath: " + xpath);
    }
}
