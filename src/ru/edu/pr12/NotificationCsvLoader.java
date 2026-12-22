package ru.edu.pr12;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Разбор CSV для data-driven и интерактивного режимов. Правил отправки здесь нет — строка превращается
// в NotificationRequest и уходит в NotificationService.notify.
public final class NotificationCsvLoader {

    // Результат одной строки: result.success() — отправлено (OK), иначе FAIL с причиной в details
    public record LineResult(int lineNumber, String raw, String expected, NotificationResult result) {
        public String actual() {
            return result.success() ? "OK" : "FAIL";
        }

        @Override
        public String toString() {
            return "строка " + lineNumber + ": " + actual() + " " + result.details();
        }
    }

    private NotificationCsvLoader() {
    }

    // Формат type;recipient;message, необязательное 4-е поле expected (OK / FAIL). Строки «#...» — комментарии.
    public static List<LineResult> process(Path file, NotificationService service) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IOException("файл не найден: " + file);
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<LineResult> results = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {             // строка 0 — заголовок
            String row = lines.get(i);
            if (row.isBlank() || row.startsWith("#")) {
                continue;
            }
            String[] f = row.split(";", -1);
            String expected = f.length == 4 ? f[3].strip() : "";
            NotificationResult result;
            if (f.length != 3 && f.length != 4) {
                result = new NotificationResult(false, "format: ожидается type;recipient;message, полей " + f.length);
            } else if (hasOuterSpaces(f[0]) || hasOuterSpaces(f[1]) || hasOuterSpaces(f[2])) {
                result = new NotificationResult(false, "format: пробелы вокруг поля");
            } else {
                ChannelType type = parseType(f[0]);
                result = type == null
                        ? new NotificationResult(false, "format: неизвестный тип \"" + f[0] + "\"")
                        : service.notify(new NotificationRequest(type, f[1], f[2]));
            }
            results.add(new LineResult(i + 1, row, expected, result));
        }
        return results;
    }

    private static boolean hasOuterSpaces(String field) {
        return !field.equals(field.strip());
    }

    private static ChannelType parseType(String s) {
        for (ChannelType t : ChannelType.values()) {
            if (t.name().equals(s)) {
                return t;
            }
        }
        return null;
    }
}
