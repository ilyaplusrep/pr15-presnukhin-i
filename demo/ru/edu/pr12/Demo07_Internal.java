package ru.edu.pr12;

// Пункт 7. InternalChannel: непустой идентификатор и результат «internal».
public class Demo07_Internal {
    public static void main(String[] args) {
        InternalChannel in = new InternalChannel();
        NotificationRequest good = new NotificationRequest(ChannelType.INTERNAL, "u-100", "Task updated");
        NotificationRequest empty = new NotificationRequest(ChannelType.INTERNAL, "", "Task updated");
        boolean s1 = in.supports(good);
        boolean s2 = in.supports(empty);
        NotificationResult res = in.send(good);
        System.out.println("Пункт 7. InternalChannel: recipient() != null && !recipient().isBlank()");
        System.out.println("supports(\"u-100\") = " + s1);
        System.out.println("supports(\"\")      = " + s2);
        System.out.println("send(u-100)       = " + res);
        System.out.println(s1 && !s2 && res.success() ? "ИТОГ: OK" : "ИТОГ: FAIL");
    }
}
