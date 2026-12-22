package ru.edu.pr12;

// Пункт 16. OCP на примере канала MATRIX (вариант 16; PUSH подключается точно так же).
public class Demo16_Ocp {
    public static void main(String[] args) {
        System.out.println("Пункт 16. Новый канал без правки существующих каналов и сервиса");
        System.out.println("  1) ChannelType: " + java.util.Arrays.toString(ChannelType.values()) + "  ← добавлен MATRIX");
        System.out.println("  2) class MatrixChannel implements NotificationChannel");
        NotificationChannel c = new ChannelFactory().get(ChannelType.MATRIX);
        System.out.println("  3) ChannelFactory: case MATRIX -> new MatrixChannel();  get(MATRIX) → " + c.getClass().getSimpleName());
        NotificationService service = new NotificationService(new ChannelFactory());
        NotificationResult ok = service.notify(new NotificationRequest(ChannelType.MATRIX, "!room", "Deploy finished"));
        NotificationResult bad = service.notify(new NotificationRequest(ChannelType.MATRIX, "room", "Deploy finished"));
        System.out.println("  notify(MATRIX, \"!room\") = " + ok);
        System.out.println("  notify(MATRIX, \"room\")  = " + bad);
        System.out.println("  EmailChannel, SmsChannel, InternalChannel, NotificationService — не изменялись");
        System.out.println(ok.success() && !bad.success() ? "ИТОГ: OK — R4: расширены только enum и фабрика, плюс новый класс"
                : "ИТОГ: FAIL");
    }
}
