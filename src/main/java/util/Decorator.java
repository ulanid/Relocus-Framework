package util;

import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.pagefactory.DefaultElementLocatorFactory;
import org.openqa.selenium.support.pagefactory.DefaultFieldDecorator;
import org.openqa.selenium.support.pagefactory.ElementLocator;

import java.lang.reflect.Field;

public class Decorator extends DefaultFieldDecorator {

    public Decorator(SearchContext context) {
        super(new DefaultElementLocatorFactory(context));
    }

    protected <T> T createElement(ClassLoader loader, ElementLocator locator, Class<T> clazz, String description) {
        WebElement proxy = proxyForLocator(loader, locator);
        return createInstance(clazz, proxy, description);
    }

    private <T> T createInstance(Class<T> clazz, WebElement element, String description) {
        try {
            T instance = clazz.getConstructor(WebElement.class).newInstance(element);
            if (instance instanceof CustomElement) {
                ((CustomElement) instance).description = description;
            }
            return instance;
        } catch (Exception e) {
            throw new AssertionError("WebElement can't be represented as " + clazz);
        }
    }

    private Class<?> decoratableClass(Field field) {
        Class<?> clazz = field.getType();
        try {
            clazz.getConstructor(WebElement.class);
        } catch (Exception e) {
            return null;
        }
        return clazz;
    }

    private String extractDescription(Field field) {
        AIDescription annotation = field.getAnnotation(AIDescription.class);
        if (annotation != null && !annotation.value().isEmpty()) {
            return annotation.value();
        }
        return field.getName();
    }

    @Override
    public Object decorate(ClassLoader loader, Field field) {
        Class<?> decoratableClass = decoratableClass(field);
        if (decoratableClass != null) {
            ElementLocator locator = factory.createLocator(field);
            if (locator == null) {
                return null;
            }
            String description = extractDescription(field);
            return createElement(loader, locator, decoratableClass, description);
        }
        return super.decorate(loader, field);
    }
}