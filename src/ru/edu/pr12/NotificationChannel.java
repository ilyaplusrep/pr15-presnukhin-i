package ru.edu.pr12;

// R1: единый контракт канала. supports — проверка адресата, send — отправка.
public interface NotificationChannel {
    boolean supports(NotificationRequest r);

    NotificationResult send(NotificationRequest r);
}
