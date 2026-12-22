package ru.edu.pr12;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// Пункт 19. Антипаттерн switch + new в сервисе и его исправление фабрикой и интерфейсом.
public class Demo19_Antipattern {

    // Старый подход: сервис сам выбирает и создаёт отправщика
    static String legacyNotify(ChannelType type, String recipient) {
        switch (type) {
            case EMAIL:
                return new EmailChannel().send(new NotificationRequest(type, recipient, "m")).details();
            case SMS:
                return new SmsChannel().send(new NotificationRequest(type, recipient, "m")).details();
            default:
                return "нет ветки для " + type + " — нужно править switch в сервисе";
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Пункт 19. switch (type) { case EMAIL -> new EmailSender().send(...); case SMS -> ... }");
        System.out.println("legacy(MATRIX, \"!room\")  = " + legacyNotify(ChannelType.MATRIX, "!room"));
        NotificationResult fixed = new NotificationService(new ChannelFactory())
                .notify(new NotificationRequest(ChannelType.MATRIX, "!room", "m"));
        System.out.println("service(MATRIX, \"!room\") = " + fixed + "  — сервис не менялся");
        String src = Files.readString(Path.of("src/ru/edu/pr12/NotificationService.java"), StandardCharsets.UTF_8);
        boolean clean = !src.contains("switch") && !src.contains("instanceof") && !src.contains("new EmailChannel");
        System.out.println("в NotificationService.java нет switch / instanceof / new EmailChannel: " + clean);
        System.out.println(fixed.success() && clean
                ? "ИТОГ: OK — R3 сервис не знает классов, R4 канал без правки сервиса, R5 создание в фабрике"
                : "ИТОГ: FAIL");
    }
}
