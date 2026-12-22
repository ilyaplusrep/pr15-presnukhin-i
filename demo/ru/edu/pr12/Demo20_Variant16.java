package ru.edu.pr12;

// Пункт 20. Вариант 16: часть А — канал MATRIX, часть Б — addMatrixCount в SelfCheck.
public class Demo20_Variant16 {
    public static void main(String[] args) {
        MatrixChannel m = new MatrixChannel();
        System.out.println("Пункт 20. Вариант 16");
        System.out.println("А: MatrixChannel.supports: room id начинается с ! или #");
        String[] rooms = {"room", "!room", "#general:matrix.org", ""};
        boolean[] expected = {false, true, true, false};
        boolean ok = true;
        for (int i = 0; i < rooms.length; i++) {
            boolean s = m.supports(new NotificationRequest(ChannelType.MATRIX, rooms[i], "hi"));
            ok &= s == expected[i];
            System.out.println("   supports(\"" + rooms[i] + "\") = " + s);
        }
        NotificationService service = new NotificationService(new ChannelFactory());
        System.out.println("Б: SelfCheck.addMatrixCount(r) — число успешных MATRIX-отправок в протоколе");
        int c0 = SelfCheck.addMatrixCount(service.notify(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hi")));
        int c1 = SelfCheck.addMatrixCount(service.notify(new NotificationRequest(ChannelType.MATRIX, "!room", "hi")));
        int c2 = SelfCheck.addMatrixCount(service.notify(new NotificationRequest(ChannelType.MATRIX, "room", "hi")));
        int c3 = SelfCheck.addMatrixCount(service.notify(new NotificationRequest(ChannelType.MATRIX, "#general:matrix.org", "hi")));
        System.out.println("   EMAIL → " + c0 + ", MATRIX !room → " + c1 + ", MATRIX room (отказ) → " + c2 + ", MATRIX #general → " + c3);
        ok &= c0 == 0 && c1 == 1 && c2 == 1 && c3 == 2;
        System.out.println(ok ? "ИТОГ: OK — проверки варианта в SelfCheck: строки «А:» и «Б:»" : "ИТОГ: FAIL");
    }
}
