# Практическая работа №15: базовые паттерны проектирования на прикладной задаче

Преснухин Илья, ЭФБО-12-25, вариант 16.

Модуль уведомлений корпоративной системы: отправка сообщений по каналам EMAIL, SMS, INTERNAL и MATRIX
(вариант 16). Монолитный switch заменён структурой Strategy + Factory: интерфейс `NotificationChannel`,
конкретные каналы с собственной проверкой адресата, фабрика `ChannelFactory` и сервис
`NotificationService`, получающий фабрику через конструктор (Dependency Injection). Решения по варианту
и ответы на вопросы — в [DECISIONS.md](DECISIONS.md), отчёт — [REPORT.docx](REPORT.docx).

Пакет `ru.edu.pr12` сохранён по требованию задания (исторический номер).

| Правило | Где в коде |
|---|---|
| R1 единый контракт | `NotificationChannel { supports; send }`, все каналы `implements` |
| R2 проверка адресата в канале | `EmailChannel.supports` (@), `SmsChannel.supports` (+, длина ≥ 11, цифры), `InternalChannel.supports` (не пустой), `MatrixChannel.supports` (! или #) |
| R3 сервис только через интерфейс | `NotificationService.notify`: `factory.get` → `supports` → `send`, без switch и instanceof |
| R4 расширение без правки | канал MATRIX: значение enum + ветвь фабрики + новый класс |
| R5 фабрика только создаёт | `ChannelFactory.get`: switch по `ChannelType` → `new ...Channel()` |
| A1 общие данные | `NotificationService.validate`: type ≠ null, recipient и message не пустые |
| Вариант 16, А | `MatrixChannel`: room id начинается с `!` или `#` |
| Вариант 16, Б | `SelfCheck.addMatrixCount(NotificationResult)` — число MATRIX-отправок в протоколе |

Некорректный запрос не бросает исключение, а возвращает `NotificationResult(false, ...)`:
`invalid request: <причина>` для общих данных и `invalid recipient`, если канал не принял адресата.

## Структура

```
src/ru/edu/pr12/
  NotificationChannel.java    интерфейс: supports, send
  NotificationRequest.java    record (type, recipient, message)
  NotificationResult.java     record (success, details)
  ChannelType.java            EMAIL, SMS, INTERNAL, MATRIX
  EmailChannel.java           TODO 1, 2
  SmsChannel.java             TODO 3, 4
  InternalChannel.java        готовый образец
  MatrixChannel.java          вариант 16, часть А
  ChannelFactory.java         TODO 5 + ветвь MATRIX
  NotificationService.java    DI через конструктор, проверка A1
  NotificationCsvLoader.java  разбор CSV для data-driven и интерактивного режима
  SelfCheck.java              18 базовых + 8 дополнительных + 9 проверок варианта, data-driven, ввод пути
data/sample.csv               type;recipient;message;expected
diagrams/                     activity.dot/.png, class.dot/.png
```

## Сборка и запуск (Java 21+, без Maven)

Windows:
```
run_selfcheck.bat       проверки
run_interactive.bat     проверки, затем ввод пути к CSV с клавиатуры
```

Вручную:
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr12.SelfCheck                 # проверки
java -cp out ru.edu.pr12.SelfCheck --interactive   # + путь к CSV с System.in (можно -i)
```

Запускать из корня проекта: SelfCheck читает `data/sample.csv`, а проверки R3 и R5 — исходники в `src`.

`expected` в sample.csv: `OK` — уведомление отправлено, `FAIL` — отклонено (причина печатается в выводе).
Строки, начинающиеся с `#`, — комментарии. Пробелы вокруг полей и неизвестный тип канала — ошибка формата.
Итог по файлу: 14 строк, 6 отправлено, 8 отклонено, `addMatrixCount = 2`.
