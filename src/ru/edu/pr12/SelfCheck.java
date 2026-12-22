package ru.edu.pr12;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Supplier;

public class SelfCheck {
    static final String DATA_FILE = "data/sample.csv";
    static final Path SRC = Path.of("src/ru/edu/pr12");

    private static int passed = 0;
    private static int failed = 0;

    // Протокол результатов отправки для метода части Б
    private static final List<NotificationResult> protocol = new ArrayList<>();

    public static void main(String[] args) {
        runUnitChecks();
        System.out.println("Unit: " + passed + "/" + (passed + failed) + " passed");

        int passedBefore = passed;
        int failedBefore = failed;
        runDataChecks(Path.of(DATA_FILE));
        int dataPassed = passed - passedBefore;
        System.out.println("Data-driven: " + dataPassed + "/" + (dataPassed + failed - failedBefore) + " passed");

        if (args.length > 0 && (args[0].equals("-i") || args[0].equals("--interactive"))) {
            runInteractive();
        }
    }

    static NotificationRequest req(ChannelType type, String recipient, String message) {
        return new NotificationRequest(type, recipient, message);
    }

    // ---------- Вариант 16, часть Б ----------

    // Добавляет результат в протокол и возвращает число успешных MATRIX-отправок в нём
    static int addMatrixCount(NotificationResult r) {
        protocol.add(r);
        int count = 0;
        for (NotificationResult x : protocol) {
            if (x.success() && x.details().startsWith(MatrixChannel.DETAILS_PREFIX)) {
                count++;
            }
        }
        return count;
    }

    // ---------- Режим 1: 18 базовых unit-проверок + вариант 16 ----------

    private static void runUnitChecks() {
        NotificationService service = new NotificationService(new ChannelFactory());
        EmailChannel email = new EmailChannel();
        SmsChannel sms = new SmsChannel();
        InternalChannel internal = new InternalChannel();
        ChannelFactory factory = new ChannelFactory();

        // 1: record
        NotificationRequest r1 = req(ChannelType.EMAIL, "user@example.com", "hello");
        check("1 NotificationRequest: type()=EMAIL, recipient()=user@example.com, message()=hello",
                () -> r1.type() == ChannelType.EMAIL && r1.recipient().equals("user@example.com") && r1.message().equals("hello"),
                r1::toString);

        // 2–4: EMAIL
        check("2 EmailChannel.supports(\"user@example.com\") → true (есть @)",
                () -> email.supports(req(ChannelType.EMAIL, "user@example.com", "hi")), () -> "false");
        check("3 EmailChannel.supports(\"user\") → false (нет @)",
                () -> !email.supports(req(ChannelType.EMAIL, "user", "hi")), () -> "true");
        check("4 EmailChannel.send: корректный e-mail → success=true",
                () -> email.send(r1).success(), () -> email.send(r1).toString());

        // 5–7: SMS
        check("5 SmsChannel.supports(\"+79990000000\") → true",
                () -> sms.supports(req(ChannelType.SMS, "+79990000000", "hi")), () -> "false");
        check("6 SmsChannel.supports(\"89990000000\") → false (нет +)",
                () -> !sms.supports(req(ChannelType.SMS, "89990000000", "hi")), () -> "true");
        NotificationRequest smsOk = req(ChannelType.SMS, "+79990000000", "Code 1234");
        check("7 SmsChannel.send: корректный телефон → success=true",
                () -> sms.send(smsOk).success(), () -> sms.send(smsOk).toString());

        // 8–9: INTERNAL
        check("8 InternalChannel.supports(\"u-100\") → true",
                () -> internal.supports(req(ChannelType.INTERNAL, "u-100", "hi")), () -> "false");
        check("9 InternalChannel.supports(\"\") → false",
                () -> !internal.supports(req(ChannelType.INTERNAL, "", "hi")), () -> "true");

        // 10–12: фабрика
        check("10 ChannelFactory.get(EMAIL) → EmailChannel",
                () -> factory.get(ChannelType.EMAIL).getClass() == EmailChannel.class,
                () -> factory.get(ChannelType.EMAIL).getClass().getSimpleName());
        check("11 ChannelFactory.get(SMS) → SmsChannel",
                () -> factory.get(ChannelType.SMS).getClass() == SmsChannel.class,
                () -> factory.get(ChannelType.SMS).getClass().getSimpleName());
        check("12 ChannelFactory.get(INTERNAL) → InternalChannel",
                () -> factory.get(ChannelType.INTERNAL).getClass() == InternalChannel.class,
                () -> factory.get(ChannelType.INTERNAL).getClass().getSimpleName());

        // 13–17: сервис
        check("13 notify: EMAIL с корректным адресом → success=true", () -> {
            NotificationResult r = service.notify(req(ChannelType.EMAIL, "user@example.com", "Meeting moved"));
            addMatrixCount(r);
            return r.success();
        }, () -> "success=false");
        check("14 notify: SMS с некорректным телефоном → success=false, «invalid recipient»", () -> {
            NotificationResult r = service.notify(req(ChannelType.SMS, "89990000000", "Code"));
            addMatrixCount(r);
            return !r.success() && r.details().equals("invalid recipient");
        }, () -> service.notify(req(ChannelType.SMS, "89990000000", "Code")).toString());
        check("15 notify: INTERNAL с пустым recipient → success=false", () -> {
            NotificationResult r = service.notify(req(ChannelType.INTERNAL, "", "Task"));
            addMatrixCount(r);
            return !r.success();
        }, () -> "success=true");
        check("16 notify: type=null → контролируемая ошибка, а не исключение", () -> {
            NotificationResult r = service.notify(req(null, "user@example.com", "hello"));
            addMatrixCount(r);
            return !r.success() && r.details().equals("invalid request: type is null");
        }, () -> service.notify(req(null, "user@example.com", "hello")).toString());
        check("17 notify: пустой message → контролируемая ошибка", () -> {
            NotificationResult r = service.notify(req(ChannelType.EMAIL, "admin@example.com", ""));
            addMatrixCount(r);
            return !r.success() && r.details().equals("invalid request: message is empty");
        }, () -> service.notify(req(ChannelType.EMAIL, "admin@example.com", "")).toString());

        // 18: DI — фейковая фабрика на Map
        check("18 DI: фейковая фабрика в конструкторе → сервис использует подставленный канал", () -> {
            FakeChannel fake = new FakeChannel(true);
            NotificationService s = new NotificationService(new MapChannelFactory(Map.of(ChannelType.EMAIL, fake)));
            NotificationResult r = s.notify(req(ChannelType.EMAIL, "anything", "hello"));
            return r.success() && r.details().equals("fake") && fake.supportsCalls == 1 && fake.sendCalls == 1;
        }, () -> "сервис не обратился к фейковому каналу");

        // Дополнительные
        check("доп: SmsChannel \"+7999000000\" (11 символов, граница MIN_LENGTH) → true",
                () -> sms.supports(req(ChannelType.SMS, "+7999000000", "hi")), () -> "false");
        check("доп: SmsChannel \"+799900000\" (10 символов) → false",
                () -> !sms.supports(req(ChannelType.SMS, "+799900000", "hi")), () -> "true");
        check("доп: SmsChannel \"+7999000000a\" и \"+7 9990000000\" → false (после + только цифры)",
                () -> !sms.supports(req(ChannelType.SMS, "+7999000000a", "hi"))
                        && !sms.supports(req(ChannelType.SMS, "+7 9990000000", "hi")), () -> "true");
        check("доп: supports=false → send не вызывается (R2)", () -> {
            FakeChannel fake = new FakeChannel(false);
            NotificationResult r = new NotificationService(new MapChannelFactory(Map.of(ChannelType.SMS, fake)))
                    .notify(req(ChannelType.SMS, "bad", "hello"));
            return !r.success() && r.details().equals("invalid recipient") && fake.sendCalls == 0;
        }, () -> "send был вызван");
        check("доп: полиморфизм — три канала в List<NotificationChannel>, send у каждого свой", () -> {
            List<NotificationChannel> channels = List.of(email, sms, internal);
            List<NotificationRequest> requests = List.of(r1, smsOk, req(ChannelType.INTERNAL, "u-100", "Task"));
            List<String> details = new ArrayList<>();
            for (int i = 0; i < channels.size(); i++) {
                NotificationChannel c = channels.get(i);
                if (c.supports(requests.get(i))) {
                    details.add(c.send(requests.get(i)).details());
                }
            }
            return details.equals(List.of("EMAIL sent to user@example.com", "SMS sent to +79990000000", "internal"));
        }, () -> "другие details");
        check("доп: R1 — фабрика возвращает канал для каждого значения ChannelType", () -> {
            for (ChannelType t : ChannelType.values()) {
                if (factory.get(t) == null) {
                    return false;
                }
            }
            return true;
        }, () -> "null");
        checkSource("доп: R3 — в NotificationService нет switch, instanceof и new *Channel",
                "NotificationService.java", List.of("switch", "instanceof", "new EmailChannel", "new SmsChannel",
                        "new InternalChannel", "new MatrixChannel"));
        checkSource("доп: R5 — ChannelFactory не вызывает supports() и send()",
                "ChannelFactory.java", List.of(".supports(", ".send("));

        // Вариант 16, часть А: канал MATRIX
        MatrixChannel matrix = new MatrixChannel();
        check("А: MatrixChannel.supports(\"room\") → false (нет префикса)",
                () -> !matrix.supports(req(ChannelType.MATRIX, "room", "hi")), () -> "true");
        check("А: MatrixChannel.supports(\"!room\") → true",
                () -> matrix.supports(req(ChannelType.MATRIX, "!room", "hi")), () -> "false");
        check("А: MatrixChannel.supports(\"#general:matrix.org\") → true, \"\" и \"!\" → false",
                () -> matrix.supports(req(ChannelType.MATRIX, "#general:matrix.org", "hi"))
                        && !matrix.supports(req(ChannelType.MATRIX, "", "hi"))
                        && !matrix.supports(req(ChannelType.MATRIX, "!", "hi")), () -> "не совпало");
        check("А: ChannelFactory.get(MATRIX) → MatrixChannel; notify(\"!room\") → «MATRIX sent to !room»", () -> {
            NotificationResult r = service.notify(req(ChannelType.MATRIX, "!room", "Deploy finished"));
            return factory.get(ChannelType.MATRIX).getClass() == MatrixChannel.class
                    && r.success() && r.details().equals("MATRIX sent to !room");
        }, () -> service.notify(req(ChannelType.MATRIX, "!room", "Deploy finished")).toString());
        check("А: notify(MATRIX, \"room\") → «invalid recipient» тем же сервисом без изменений", () -> {
            NotificationResult r = service.notify(req(ChannelType.MATRIX, "room", "hi"));
            return !r.success() && r.details().equals("invalid recipient");
        }, () -> service.notify(req(ChannelType.MATRIX, "room", "hi")).toString());

        // Вариант 16, часть Б: addMatrixCount
        check("Б: базовые проверки (13–17) без MATRIX → addMatrixCount = 0",
                () -> addMatrixCount(service.notify(r1)) == 0, () -> String.valueOf(protocol.size()));
        check("Б: успешная отправка MATRIX \"!room\" → 1",
                () -> addMatrixCount(service.notify(req(ChannelType.MATRIX, "!room", "Deploy finished"))) == 1,
                () -> "не 1");
        check("Б: отклонённый MATRIX \"room\" не считается → по-прежнему 1",
                () -> addMatrixCount(service.notify(req(ChannelType.MATRIX, "room", "hi"))) == 1, () -> "не 1");
        check("Б: EMAIL не считается, второй MATRIX \"#general:matrix.org\" → 2", () -> {
            int afterEmail = addMatrixCount(service.notify(req(ChannelType.EMAIL, "boss@example.com", "hi")));
            int afterMatrix = addMatrixCount(service.notify(req(ChannelType.MATRIX, "#general:matrix.org", "Standup")));
            return afterEmail == 1 && afterMatrix == 2;
        }, () -> "не 1 и 2");
    }

    // Фейковый канал: поведение supports задано заранее, вызовы считаются
    static class FakeChannel implements NotificationChannel {
        private final boolean accept;
        int supportsCalls = 0;
        int sendCalls = 0;

        FakeChannel(boolean accept) {
            this.accept = accept;
        }

        @Override
        public boolean supports(NotificationRequest r) {
            supportsCalls++;
            return accept;
        }

        @Override
        public NotificationResult send(NotificationRequest r) {
            sendCalls++;
            return new NotificationResult(true, "fake");
        }
    }

    // Фейковая фабрика: вместо switch возвращает заранее подготовленный канал из Map
    static class MapChannelFactory extends ChannelFactory {
        private final Map<ChannelType, NotificationChannel> channels;

        MapChannelFactory(Map<ChannelType, NotificationChannel> channels) {
            this.channels = new EnumMap<>(channels);
        }

        @Override
        public NotificationChannel get(ChannelType t) {
            return channels.get(t);
        }
    }

    // ---------- Режим 2: data-driven по sample.csv ----------

    static void runDataChecks(Path file) {
        NotificationService service = new NotificationService(new ChannelFactory());
        List<NotificationCsvLoader.LineResult> results;
        try {
            results = NotificationCsvLoader.process(file, service);
        } catch (IOException e) {
            report("data: чтение " + file, false, e.getMessage());
            return;
        }
        protocol.clear();
        int sent = 0;
        int matrixCount = 0;
        for (NotificationCsvLoader.LineResult r : results) {
            if (r.result().success()) {
                sent++;
            }
            matrixCount = addMatrixCount(r.result());
            boolean ok = r.expected().isEmpty() || r.expected().equals(r.actual());
            report("data " + r, ok, "ожидалось " + r.expected() + ", получено " + r.actual());
        }
        System.out.println("Итог " + file + ": отправлено " + sent + ", отклонено " + (results.size() - sent)
                + ", addMatrixCount = " + matrixCount);
    }

    // ---------- Режим 3: путь к CSV с клавиатуры (System.in) ----------

    private static void runInteractive() {
        Console console = System.console();
        Charset cs = console != null ? console.charset() : StandardCharsets.UTF_8;
        Scanner scanner = new Scanner(System.in, cs);
        System.out.println();
        System.out.println("Интерактивный режим: тот же NotificationService и тот же разбор, что в data-driven.");
        while (true) {
            System.out.print("Введите путь к CSV-файлу (пусто или exit — выход): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String path = scanner.nextLine().strip();
            if (path.isEmpty() || path.equals("exit")) {
                break;
            }
            NotificationService service = new NotificationService(new ChannelFactory());
            try {
                List<NotificationCsvLoader.LineResult> results = NotificationCsvLoader.process(Path.of(path), service);
                protocol.clear();
                int sent = 0;
                int matrixCount = 0;
                for (NotificationCsvLoader.LineResult r : results) {
                    System.out.println("  " + r);
                    if (r.result().success()) {
                        sent++;
                    }
                    matrixCount = addMatrixCount(r.result());
                }
                System.out.println("  отправлено " + sent + ", отклонено " + (results.size() - sent)
                        + ", addMatrixCount = " + matrixCount);
            } catch (IOException e) {
                System.out.println("  Ошибка: " + e.getMessage());
            }
        }
    }

    // ---------- Помощники ----------

    private static void check(String name, Supplier<Boolean> condition, Supplier<String> actual) {
        try {
            boolean ok = condition.get();
            report(name, ok, ok ? "" : "получено " + actual.get());
        } catch (RuntimeException e) {
            report(name, false, "неожиданное исключение " + e);
        }
    }

    // Проверка исходного кода: запрещённые конструкции вне комментариев. Без каталога src — пропуск.
    private static void checkSource(String name, String file, List<String> forbidden) {
        Path path = SRC.resolve(file);
        if (!Files.isRegularFile(path)) {
            System.out.println("SKIP " + name + ": нет " + path + " (запуск не из корня проекта)");
            return;
        }
        try {
            List<String> found = new ArrayList<>();
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                int comment = line.indexOf("//");
                String code = comment >= 0 ? line.substring(0, comment) : line;
                for (String f : forbidden) {
                    if (code.contains(f)) {
                        found.add(f);
                    }
                }
            }
            report(name, found.isEmpty(), "найдено " + found);
        } catch (IOException e) {
            report(name, false, e.getMessage());
        }
    }

    private static void report(String name, boolean ok, String reason) {
        if (ok) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name + ": " + reason);
        }
    }
}
