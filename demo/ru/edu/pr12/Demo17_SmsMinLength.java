package ru.edu.pr12;

// Пункт 17. Граница длины телефона. run_demo 17 сам меняет MIN_LENGTH 11 → 12, показывает и возвращает обратно.
public class Demo17_SmsMinLength {
    public static void main(String[] args) {
        SmsChannel sms = new SmsChannel();
        String len11 = "+7999000000";
        String len12 = "+79990000000";
        boolean s11 = sms.supports(new NotificationRequest(ChannelType.SMS, len11, "hi"));
        boolean s12 = sms.supports(new NotificationRequest(ChannelType.SMS, len12, "hi"));
        int min = SmsChannel.MIN_LENGTH;
        System.out.println("Пункт 17. SmsChannel.MIN_LENGTH = " + min);
        System.out.println("supports(\"" + len11 + "\") длина 11 = " + s11 + "   ожидается " + (11 >= min));
        System.out.println("supports(\"" + len12 + "\") длина 12 = " + s12 + "   ожидается " + (12 >= min));
        boolean ok = s11 == (11 >= min) && s12 == (12 >= min);
        System.out.println(ok ? "ИТОГ: OK — изменилась одна константа в SmsChannel; в SelfCheck меняется ожидание проверки «+7999000000»"
                : "ИТОГ: FAIL");
    }
}
