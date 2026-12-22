package ru.edu.pr12;

import java.util.List;

// Пункт 14. Полиморфизм: одна переменная интерфейсного типа, вызов нужной реализации без instanceof.
public class Demo14_Polymorphism {
    public static void main(String[] args) {
        List<NotificationChannel> channels = List.of(new EmailChannel(), new SmsChannel(), new InternalChannel());
        List<NotificationRequest> requests = List.of(
                new NotificationRequest(ChannelType.EMAIL, "user@example.com", "Meeting moved"),
                new NotificationRequest(ChannelType.SMS, "+79990000000", "Code 1234"),
                new NotificationRequest(ChannelType.INTERNAL, "u-100", "Task updated"));
        System.out.println("Пункт 14. for (NotificationChannel c : channels) c.supports(r); c.send(r);");
        boolean ok = true;
        for (int i = 0; i < channels.size(); i++) {
            NotificationChannel c = channels.get(i);
            NotificationRequest r = requests.get(i);
            boolean s = c.supports(r);
            NotificationResult res = c.send(r);
            ok &= s && res.success();
            System.out.println(c.getClass().getSimpleName() + ": supports = " + s + ", send = " + res.details());
        }
        System.out.println(ok ? "ИТОГ: OK — реализацию выбирает JVM по фактическому классу объекта (динамическая диспетчеризация)"
                : "ИТОГ: FAIL");
    }
}
