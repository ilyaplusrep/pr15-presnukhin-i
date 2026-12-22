package ru.edu.pr12;

// Вариант 16, часть А: канал MATRIX (мост в Matrix-мессенджер). Существующие каналы не менялись (R4).
public class MatrixChannel implements NotificationChannel {
    static final String DETAILS_PREFIX = "MATRIX sent to ";

    // R2: room id начинается с «!» (id комнаты) или «#» (алиас) и после префикса есть имя
    @Override
    public boolean supports(NotificationRequest r) {
        String room = r.recipient();
        return room != null && room.length() > 1 && (room.startsWith("!") || room.startsWith("#"))
                && !room.substring(1).isBlank();
    }

    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, DETAILS_PREFIX + r.recipient());
    }
}
