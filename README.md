# TeleBot-ParserNews

Антифрод-бот для Telegram: собирает новости из RSS (ЦБ, СМИ и др.) и Telegram-каналов (через rsshub), фильтрует по ключевым словам, поддерживает подписки, архив, поиск и пагинацию.

## Возможности
- /start — главное меню с кнопками (неделя, архив, подписка, канал, помощь, выход).
- Новости за неделю с inline-пагинацией.
- Архив (неделя/месяц/квартал/все) с пагинацией.
- Поиск по ключевому слову с пагинацией.
- Подписка/отписка, уведомления с inline-кнопками.
- Список ключевых слов: /keywords.
- Кэш новостей и подписчиков в JSON (файлы в каталоге `storage`).

## Быстрый старт (Docker + rsshub)
Требуется Docker/Compose и доступ к интернету.

1. В корне проекта заполните `src/main/resources/application.properties`:
   ```
   app.bot.token=<ТОКЕН_БОТА_ОТ_BotFather>
   app.bot.username=<username_бота_без_@>
   app.bot.channel-url=https://t.me/<ваш_канал_или_бот>
   ```
   Остальные параметры можно оставить по умолчанию.

2. Запуск:
   ```
   docker compose up --build
   ```
   Поднимутся два сервиса:
   - `rsshub` (порт 1200) — конвертер Telegram-каналов в RSS.
   - `bot` — Spring Boot приложение.

   Данные (кэш/подписчики) пишутся в `./storage` на хосте.

3. Проверка логов:
   ```
   docker compose logs -f bot
   ```
   В логах должны быть строки вида `Starting scheduled RSS refresh` и `RSS refresh completed: ... items processed`.

4. Останов:
   ```
   docker compose down
   ```

## Запуск без Docker (локально)
- Убедитесь, что установлен JDK 21+ и Gradle (или используйте `./gradlew`).
- Заполните `src/main/resources/application.properties` (токен/username).
- Запустите:
  ```
  ./gradlew bootRun
  ```
  или
  ```
  ./gradlew bootJar
  java -jar build/libs/*-SNAPSHOT.jar
  ```

## Настройка источников
Источники по умолчанию заданы в `BotProperties` (Java). Если хотите использовать свои, раскомментируйте/добавьте `app.bot.sources` в `application.properties`:
```
app.bot.sources=https://tass.ru/rss/v2.xml,http://rsshub:1200/telegram/channel/cyberpolice_rus,...
```
Для Telegram-каналов используется rsshub. В docker-compose бот обращается к нему по имени `rsshub`. Если запускаете локально без compose, замените на `http://localhost:1200/...` и запустите rsshub отдельно.

## Cron-задачи
- Обновление RSS: `app.bot.feed.cron` (по умолчанию каждые 10 минут: `0 */10 * * * *`).
- Уведомления: `app.bot.scheduler.cron` (по умолчанию раз в день в 09:00: `0 0 9 * * *`).

## Файлы кэша и подписчиков
- `storage/news-cache.json` — сохраняется при успешном обновлении RSS.
- `storage/subscribers.json` — создаётся при первой подписке/отписке.
Если файлы удалены, они появятся после первой записи. Bind-mount `./storage` в compose обеспечивает сохранность на хосте.

## Известные моменты
- Telegram long polling — публичный IP не требуется, нужен исходящий доступ к api.telegram.org:443.
- Если rsshub недоступен или отвечает 429/522, можно временно удалить TG-источники из списка или поднять свой rsshub (входит в compose).
- Для теста cron можно временно снизить частоту (например, `0 */2 * * * *`), потом вернуть штатные значения.
