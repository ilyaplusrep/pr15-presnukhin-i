package ru.edu.pr12;

// Пункт 8. ChannelFactory.get: switch по ChannelType → конкретный класс, тип результата — интерфейс.
public class Demo08_Factory {
    public static void main(String[] args) {
        ChannelFactory factory = new ChannelFactory();
        System.out.println("Пункт 8. ChannelFactory.get(type) возвращает NotificationChannel");
        ChannelType[] types = {ChannelType.EMAIL, ChannelType.SMS, ChannelType.INTERNAL};
        Class<?>[] expected = {EmailChannel.class, SmsChannel.class, InternalChannel.class};
        boolean ok = true;
        for (int i = 0; i < types.length; i++) {
            NotificationChannel c = factory.get(types[i]);
            ok &= c.getClass() == expected[i];
            System.out.println("get(" + types[i] + ") → " + c.getClass().getSimpleName());
        }
        System.out.println(ok ? "ИТОГ: OK — фабрика только создаёт объект, сервис видит лишь NotificationChannel"
                : "ИТОГ: FAIL");
    }
}
