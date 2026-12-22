package ru.edu.pr12;

// R3: сервис работает только через NotificationChannel; фабрика передаётся через конструктор (DI).
public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory f) {
        factory = f;
    }

    public NotificationResult notify(NotificationRequest r) {
        String error = validate(r);                              // A1: общие данные запроса
        if (error != null) {
            return new NotificationResult(false, "invalid request: " + error);
        }
        NotificationChannel c = factory.get(r.type());
        if (!c.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return c.send(r);
    }

    // Проверки, общие для всех каналов: формат адресата здесь не проверяется (это supports канала)
    private static String validate(NotificationRequest r) {
        if (r == null) {
            return "request is null";
        }
        if (r.type() == null) {
            return "type is null";
        }
        if (r.recipient() == null || r.recipient().isBlank()) {
            return "recipient is empty";
        }
        if (r.message() == null || r.message().isBlank()) {
            return "message is empty";
        }
        return null;
    }
}
