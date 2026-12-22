package ru.edu.pr12;

// Пункт 11. record NotificationResult: успешный и неуспешный результат в одном формате.
public class Demo11_Result {
    public static void main(String[] args) {
        NotificationResult ok = new NotificationResult(true, "EMAIL sent to user@example.com");
        NotificationResult fail = new NotificationResult(false, "invalid recipient");
        System.out.println("Пункт 11. record NotificationResult(boolean success, String details)");
        System.out.println("ok.success()   = " + ok.success() + ",  ok.details()   = " + ok.details());
        System.out.println("fail.success() = " + fail.success() + ", fail.details() = " + fail.details());
        System.out.println(ok.success() && !fail.success()
                ? "ИТОГ: OK — все каналы и сервис возвращают один тип, вызывающему не важно, какой канал работал"
                : "ИТОГ: FAIL");
    }
}
