package ru.edu.pr12;

// Пункт 15. R5: фабрика создаёт, канал проверяет и отправляет, сервис координирует. Этапы по отдельности.
public class Demo15_Responsibility {
    public static void main(String[] args) {
        NotificationRequest r = new NotificationRequest(ChannelType.SMS, "+79990000000", "Code 1234");
        System.out.println("Пункт 15. Разделение ответственности на запросе " + r);
        NotificationChannel c = new ChannelFactory().get(r.type());
        System.out.println("  ChannelFactory.get  → " + c.getClass().getSimpleName() + "   (только создание)");
        boolean s = c.supports(r);
        System.out.println("  channel.supports    → " + s + "   (проверка адресата — в канале)");
        NotificationResult res = c.send(r);
        System.out.println("  channel.send        → " + res + "   (отправка — в канале)");
        NotificationResult viaService = new NotificationService(new ChannelFactory()).notify(r);
        System.out.println("  service.notify      → " + viaService + "   (те же шаги в нужном порядке)");
        System.out.println(s && res.equals(viaService) ? "ИТОГ: OK" : "ИТОГ: FAIL");
    }
}
