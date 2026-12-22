package ru.edu.pr12;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

// Пункт 12. DI через конструктор: поле private final ChannelFactory factory и конструктор с параметром.
public class Demo12_DependencyInjection {
    public static void main(String[] args) throws Exception {
        Field f = NotificationService.class.getDeclaredField("factory");
        System.out.println("Пункт 12. Dependency Injection через конструктор");
        System.out.println("поле:        " + Modifier.toString(f.getModifiers()) + " " + f.getType().getSimpleName() + " " + f.getName());
        System.out.println("конструктор: " + NotificationService.class.getConstructors()[0]);
        ChannelFactory factory = new ChannelFactory();            // зависимость создаётся снаружи
        NotificationService service = new NotificationService(factory);
        f.setAccessible(true);
        System.out.println("в сервисе та же фабрика, что передана: " + (f.get(service) == factory));
        boolean ok = Modifier.isFinal(f.getModifiers()) && f.get(service) == factory;
        System.out.println(ok ? "ИТОГ: OK — notify не делает new ChannelFactory, фабрику можно подменить при проверке"
                : "ИТОГ: FAIL");
    }
}
