package ru.edu.pr12;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Пункт 18. data-driven: строка CSV → NotificationRequest → notify → сверка с expected.
public class Demo18_CsvData {
    public static void main(String[] args) throws Exception {
        Path file = Path.of("data/sample.csv");
        System.out.println("Пункт 18. " + file + " (разделитель «;», # — комментарий)");
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        System.out.println("заголовок: " + lines.get(0));
        System.out.println("пример:    " + lines.get(2) + "  →  new NotificationRequest(EMAIL, \"user@example.com\", \"Meeting moved\")");
        List<NotificationCsvLoader.LineResult> results =
                NotificationCsvLoader.process(file, new NotificationService(new ChannelFactory()));
        int pass = 0;
        for (NotificationCsvLoader.LineResult r : results) {
            boolean ok = r.expected().isEmpty() || r.expected().equals(r.actual());
            pass += ok ? 1 : 0;
            System.out.println((ok ? "PASS " : "FAIL ") + r);
        }
        System.out.println(pass + "/" + results.size() + " строк совпали с expected");
        System.out.println(pass == results.size() ? "ИТОГ: OK — PASS: фактический OK/FAIL совпал с колонкой expected" : "ИТОГ: FAIL");
    }
}
