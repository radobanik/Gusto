package gusto;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "gusto")
public class AppContext {
    private static ApplicationContext context;

    public AppContext() {
    }

    public static ApplicationContext getContext() {
        if (context == null) {
            context = new AnnotationConfigApplicationContext(AppContext.class);
        }

        return context;
    }

    public static <T> T getClass(Class<T> tclass) {
        return getContext().getBean(tclass);
    }
}
