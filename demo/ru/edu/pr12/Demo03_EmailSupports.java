package ru.edu.pr12;

// Пункт 3. EmailChannel.supports: адресат не пустой и содержит «@».
public class Demo03_EmailSupports {
    public static void main(String[] args) {
        EmailChannel email = new EmailChannel();
        boolean good = email.supports(new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hi"));
        boolean bad = email.supports(new NotificationRequest(ChannelType.EMAIL, "user", "hi"));
        System.out.println("Пункт 3. EmailChannel.supports: recipient != null && !isBlank() && contains(\"@\")");
        System.out.println("supports(\"user@example.com\") = " + good);
        System.out.println("supports(\"user\")             = " + bad);
        System.out.println(good && !bad ? "ИТОГ: OK — правило формата e-mail знает только EmailChannel, сервис его не дублирует"
                : "ИТОГ: FAIL");
    }
}
