# Draconic Insight M1: QA

Дата: 2026-12-14. База: `7cfe16a2498db30b530da9615ea79d44feca8327`. Статус: **IMPLEMENTED / BUILD_PENDING**. Исторический QA 0.2.1 в корне не относится к M1 и не изменён.

| Что проверено | Результат и граница |
|---|---|
| Чистый checkout рабочей базы | HEAD совпал с удалённым `feature/beacons-conduits`; настройки 26.1.2/.126 и координаты SEMI прочитаны из этой ветки. |
| Java 25 | Temurin `javac 25.0.5.1`; `--release 25 -Xlint:all -Werror` для автономной части. |
| Тесты каталога | **7/7 PASS**: точные 10 ID, стабильные уникальные recipe ID, неверный формат/уровень, дубликат, пустой lookup, частичный lookup/повторная резолюция, непустые раздельные ключи. Без реального реестра Minecraft. |
| JSON / EN/RU | **PASS**: 9 непустых M1 ключей, паритет всех 79 ключей на локаль, дубли ключей не допускаются. |
| Удалённый DE | Статически 10/10 ID объявлены в настоящих `ITEMS.register` на `31723cf`. Stage 12 и runtime registry: **NOT RUN**. |
| API SEMI | Сверены сигнатуры `new EmiInfoRecipe(List<EmiIngredient>, List<Component>, Identifier)`, `EmiRegistry.addRecipe(EmiRecipe)`, `EmiStack.of(ItemLike)`; текущая игра использует `Identifier`. В SEMI serializer подтверждён `Registry.get(Identifier)` с Optional holder. Нативная Info-категория предоставляется API, повторная регистрация следует за `EmiRecipes.clear()`. Это статическая сверка, не интеграционная компиляция. |
| Gradle Wrapper 9.2.1 | Попытка `./gradlew compileJava --no-daemon --no-configuration-cache --console=plain` остановилась при загрузке дистрибутива: `java.net.SocketException: Network is unreachable`. |
| Уже установленный локальный Gradle 9.9.4 | Повторный автономный запуск Gradle с теми же настройками остановился до компиляции: не разрешился `org.gradle.toolchains.foojay-resolver-convention:1.0.0` в Gradle Plugin Portal. Сетевые ограничения и конфигурацию проекта не обходил. |
| Полная сборка / JAR / игра | **NOT RUN**: интеграционные классы не собраны с реальными Minecraft/SEMI зависимостями; JAR не произведён. Клиент/сервер не запускались. Карточки, reload, отсутствие дублей в рабочем профиле и Stage 12 остаются runtime-проверкой. |

Команды автономной проверки: `JAVA_HOME=<jdk-25> bash scripts/test-draconic-insight.sh`, `git diff --check`. Дополнительно сверены удалённые исходники DE и SEMI на закреплённых SHA. Codex, ChatGPT Work, VPS и игровой клиент не использованы.
