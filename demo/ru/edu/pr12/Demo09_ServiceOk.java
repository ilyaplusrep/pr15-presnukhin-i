package ru.edu.pr12;

// Пункт 9. NotificationService.notify для корректного EMAIL: factory.get → supports → send.
public class Demo09_ServiceOk {
    public static void main(String[] args) {
        ChannelFactory factory = new ChannelFactory();
        NotificationService service = new NotificationService(factory);
        NotificationRequest r = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "Meeting moved");
        System.out.println("Пункт 9. notify(" + r + ")");
        NotificationChannel c = factory.get(r.type());
        System.out.println("  1) factory.get(EMAIL) → " + c.getClass().getSimpleName());
        System.out.println("  2) c.supports(r)      → " + c.supports(r));
        NotificationResult result = service.notify(r);
        System.out.println("  3) c.send(r)          → " + result);
        System.out.println(result.success() ? "ИТОГ: OK — сервис не пишет new EmailChannel, канал ему даёт фабрика"
                : "ИТОГ: FAIL");
    }
}
