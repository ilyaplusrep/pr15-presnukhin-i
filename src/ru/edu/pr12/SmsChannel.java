package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    static final int MIN_LENGTH = 11;

    // TODO 3 (R2): начинается с «+», длина ≥ MIN_LENGTH, после «+» только цифры
    @Override
    public boolean supports(NotificationRequest r) {
        String phone = r.recipient();
        if (phone == null || !phone.startsWith("+") || phone.length() < MIN_LENGTH) {
            return false;
        }
        for (int i = 1; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // TODO 4: успешный результат с деталями
    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "SMS sent to " + r.recipient());
    }
}
