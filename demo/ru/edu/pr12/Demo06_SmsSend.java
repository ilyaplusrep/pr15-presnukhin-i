package ru.edu.pr12;

// Пункт 6. SmsChannel.send: отправка и результат. supports — проверка, send — действие.
public class Demo06_SmsSend {
    public static void main(String[] args) {
        SmsChannel sms = new SmsChannel();
        NotificationRequest r = new NotificationRequest(ChannelType.SMS, "+79990000000", "Code 1234");
        System.out.println("Пункт 6. SmsChannel.send");
        System.out.println("supports(r) = " + sms.supports(r) + "  (только проверка, ничего не отправляет)");
        NotificationResult result = sms.send(r);
        System.out.println("send(r)     = " + result);
        System.out.println("success()   = " + result.success() + ", details() = " + result.details());
        System.out.println(result.success() ? "ИТОГ: OK — send вызывается сервисом только после supports = true"
                : "ИТОГ: FAIL");
    }
}
