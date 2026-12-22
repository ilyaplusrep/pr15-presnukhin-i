package ru.edu.pr12;

// Пункт 1. record NotificationRequest: три компонента и автоматически созданные accessor-методы.
public class Demo01_Request {
    public static void main(String[] args) {
        NotificationRequest r = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hello");
        System.out.println("Пункт 1. record NotificationRequest(ChannelType type, String recipient, String message)");
        System.out.println("r.type()      = " + r.type());
        System.out.println("r.recipient() = " + r.recipient());
        System.out.println("r.message()   = " + r.message());
        System.out.println("r.toString()  = " + r);
        NotificationRequest same = new NotificationRequest(ChannelType.EMAIL, "user@example.com", "hello");
        System.out.println("r.equals(такой же запрос) = " + r.equals(same) + " (equals и hashCode тоже созданы автоматически)");
        boolean ok = r.type() == ChannelType.EMAIL && r.recipient().equals("user@example.com") && r.message().equals("hello");
        System.out.println(ok ? "ИТОГ: OK — accessor называются как компоненты, без get; полей-сеттеров нет, record неизменяем"
                : "ИТОГ: FAIL");
    }
}
