package ru.edu.pr12;

// R5: фабрика только создаёт канал по типу, не проверяет адресата и не отправляет.
public class ChannelFactory {

    // TODO 5: switch по типу — единственное место в проекте, где перечислены конкретные каналы
    public NotificationChannel get(ChannelType t) {
        return switch (t) {
            case EMAIL -> new EmailChannel();
            case SMS -> new SmsChannel();
            case INTERNAL -> new InternalChannel();
            case MATRIX -> new MatrixChannel();   // вариант 16
        };
    }
}
