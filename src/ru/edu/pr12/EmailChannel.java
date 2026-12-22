package ru.edu.pr12;

public class EmailChannel implements NotificationChannel {

    // TODO 1 (R2): адресат не пустой и содержит «@»
    @Override
    public boolean supports(NotificationRequest r) {
        String recipient = r.recipient();
        return recipient != null && !recipient.isBlank() && recipient.contains("@");
    }

    // TODO 2: успешный результат с деталями
    @Override
    public NotificationResult send(NotificationRequest r) {
        return new NotificationResult(true, "EMAIL sent to " + r.recipient());
    }
}
