package ru.edu.pr12;

// Пункт 10. Некорректный телефон: supports = false → «invalid recipient», send не вызывается.
public class Demo10_ServiceBad {
    public static void main(String[] args) {
        int[] sendCalls = {0};
        // Тот же SmsChannel, но со счётчиком вызовов send — видно, что отправки не было
        SmsChannel counting = new SmsChannel() {
            @Override
            public NotificationResult send(NotificationRequest r) {
                sendCalls[0]++;
                return super.send(r);
            }
        };
        ChannelFactory factory = new ChannelFactory() {
            @Override
            public NotificationChannel get(ChannelType t) {
                return counting;
            }
        };
        NotificationService service = new NotificationService(factory);
        NotificationRequest r = new NotificationRequest(ChannelType.SMS, "89990000000", "Code 1234");
        NotificationResult result = service.notify(r);
        System.out.println("Пункт 10. notify(" + r + ")");
        System.out.println("result          = " + result);
        System.out.println("вызовов send()  = " + sendCalls[0]);
        boolean ok = !result.success() && result.details().equals("invalid recipient") && sendCalls[0] == 0;
        System.out.println(ok ? "ИТОГ: OK — контролируемая ошибка вместо исключения, отправки не было (R2)" : "ИТОГ: FAIL");
    }
}
