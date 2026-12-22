package ru.edu.pr12;

// Пункт 4. EmailChannel.send возвращает NotificationResult (success + details).
public class Demo04_EmailSend {
    public static void main(String[] args) {
        NotificationRequest r = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "Meeting moved");
        NotificationResult result = new EmailChannel().send(r);
        System.out.println("Пункт 4. EmailChannel.send(" + r + ")");
        System.out.println("result           = " + result);
        System.out.println("result.success() = " + result.success());
        System.out.println("result.details() = " + result.details());
        System.out.println(result.success() ? "ИТОГ: OK — объект, а не boolean: кроме признака успеха есть описание для журнала"
                : "ИТОГ: FAIL");
    }
}
