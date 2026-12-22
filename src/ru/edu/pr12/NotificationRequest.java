package ru.edu.pr12;

// Иммутабельный запрос на отправку: type(), recipient(), message() создаются автоматически.
public record NotificationRequest(ChannelType type, String recipient, String message) {
}
