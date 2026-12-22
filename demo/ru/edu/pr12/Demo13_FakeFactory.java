package ru.edu.pr12;

import java.util.Map;

// Пункт 13. Фейковая фабрика на Map<ChannelType, NotificationChannel> с заранее подготовленным каналом.
public class Demo13_FakeFactory {

    static class FakeChannel implements NotificationChannel {
        int calls = 0;

        @Override
        public boolean supports(NotificationRequest r) {
            calls++;
            return true;
        }

        @Override
        public NotificationResult send(NotificationRequest r) {
            calls++;
            return new NotificationResult(true, "fake channel got: " + r.message());
        }
    }

    static class MapFactory extends ChannelFactory {
        private final Map<ChannelType, NotificationChannel> map;

        MapFactory(Map<ChannelType, NotificationChannel> map) {
            this.map = map;
        }

        @Override
        public NotificationChannel get(ChannelType t) {
            return map.get(t);
        }
    }

    public static void main(String[] args) {
        FakeChannel fake = new FakeChannel();
        NotificationService service = new NotificationService(new MapFactory(Map.of(ChannelType.EMAIL, fake)));
        NotificationResult r = service.notify(new NotificationRequest(ChannelType.EMAIL, "не-email", "hello"));
        System.out.println("Пункт 13. Сервис с фейковой фабрикой");
        System.out.println("result               = " + r);
        System.out.println("вызовов фейк-канала  = " + fake.calls + " (supports + send)");
        System.out.println(r.success() && fake.calls == 2
                ? "ИТОГ: OK — сервис не знает о подмене, реальной отправки нет, проверяется только его логика"
                : "ИТОГ: FAIL");
    }
}
