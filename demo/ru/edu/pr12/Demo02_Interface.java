package ru.edu.pr12;

// Пункт 2. Общий интерфейс NotificationChannel: любой канал сохраняется в переменную интерфейсного типа.
public class Demo02_Interface {
    public static void main(String[] args) {
        System.out.println("Пункт 2. interface NotificationChannel { supports(r); send(r); }");
        NotificationChannel a = new EmailChannel();
        NotificationChannel b = new SmsChannel();
        NotificationChannel c = new InternalChannel();
        for (NotificationChannel ch : new NotificationChannel[] {a, b, c}) {
            System.out.println("NotificationChannel ch = new " + ch.getClass().getSimpleName()
                    + "()  — реализует интерфейс: " + NotificationChannel.class.isAssignableFrom(ch.getClass()));
        }
        System.out.println("ИТОГ: OK — все три класса implements NotificationChannel и обязаны реализовать supports и send");
    }
}
