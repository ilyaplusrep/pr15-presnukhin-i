package ru.edu.pr12;

// Пункт 5. SmsChannel.supports: «+» в начале, длина ≥ MIN_LENGTH, после «+» только цифры.
public class Demo05_SmsSupports {
    public static void main(String[] args) {
        SmsChannel sms = new SmsChannel();
        System.out.println("Пункт 5. SmsChannel.supports, MIN_LENGTH = " + SmsChannel.MIN_LENGTH);
        String[] phones = {"+79990000000", "89990000000", "+7999000000"};
        boolean[] expected = {true, false, true};
        boolean ok = true;
        for (int i = 0; i < phones.length; i++) {
            String p = phones[i];
            boolean res = sms.supports(new NotificationRequest(ChannelType.SMS, p, "hi"));
            ok &= res == expected[i];
            System.out.println("supports(\"" + p + "\") = " + res + "   длина " + p.length()
                    + ", начинается с + : " + p.startsWith("+"));
        }
        System.out.println("  +79990000000: + есть, 12 ≥ 11, цифры → true");
        System.out.println("  89990000000 : нет + → false уже на первом условии");
        System.out.println("  +7999000000 : 11 символов — ровно граница, ≥ включает её → true");
        System.out.println(ok ? "ИТОГ: OK" : "ИТОГ: FAIL");
    }
}
