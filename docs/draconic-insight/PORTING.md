# Draconic Insight M1: нативная справка EMI

**IMPLEMENTED / BUILD_PENDING.** Minecraft 26.1.2, NeoForge 26.1.2.126, Java 25 и SEMI `1.1.24-semi151a6c88+26.1.2`.

## База и источники

- EMI Compendium: `feature/beacons-conduits` → `7cfe16a2498db30b530da9615ea79d44feca8327`. Основа именно рабочая ветка с пятью модулями, не main и не исследовательская ветка.
- SEMI: [точная ревизия 151a6c88](https://github.com/MehanikTMYT/emi/tree/151a6c8857db9f29f42797fc23d8a0cea9b001c7). Проверены `EmiInfoRecipe`, `EmiRegistry`, `EmiStack`, `ItemEmiStackSerializer` и `EmiReloadManager`.
- DE: [порт 31723cf](https://github.com/MehanikTMYT/Draconic-Evolution/tree/31723cf93e3ecc76ce996fcf473f481388b04055), ветка `port/26.1.2`. В `DEContent` найдены все десять регистраций предметов. Более свежий локальный Stage 12 не был доступен для проверки. Удалённая ревизия служит доказательством написания ID в этом снимке, не окончательного API или баланса.
- [Предыдущий аудит](https://github.com/MehanikTMYT/EMI-Compendium/tree/41bf7e0d0174186b82cce25e32507eff2dc3cd78/docs/research). Draconic Insight использован как поведенческий справочник: код, переводы и ассеты донора не скопированы.

## Изменения

- **DraconicInsightCatalog**: чистая Java, неизменяемые записи 3 × 3 + Binder, уникальные ID, разрешение известных записей по переданному lookup.
- **DraconicInsightModule**: существующий `CompendiumModule` регистрирует по одной нативной `EmiInfoRecipe` для каждого реально присутствующего предмета. Реестр ищется по namespaced ID через Optional holder; воздух и пустой stack исключаются. Пока DE нет, модуль даже не добавляется в список, а сама регистрация также проверяет наличие DE.
- **DraconicInsightCatalogTest**: автономный тестовый класс (Java 25 без Minecraft/NeoForge), запускается `bash scripts/test-draconic-insight.sh`. Утилита также проверяет обе JSON-локали строго на уникальность ключей и паритет.
- **CompendiumModules**: добавляет интеграцию после прежних модулей, только если загружен DE. Не добавляет новый modId, плагин, обязательную DE-зависимость или отдельный JAR. Существующие регистрации и зависимости не меняются.
- 9 строковых ключей на локаль. Нативная категория EMI Info, стабильные синтетические ID `emi_compendium:/info/draconic_insight_ref/<item_path>`. На reload SEMI очищает предыдущий набор перед регистрацией; модуль не хранит ссылки из предыдущего набора и не имеет одноразового глобального флага. Не регистрирует Fusion, рецепты крафта или live HUD. Нет Jade, Ponder, Patchouli, JEI и JEMI. Тексты описывают назначение, а не неподтверждённые характеристики.

## Задание для OpenCode на DE (не запускалось Dot)

1. Создать чистый **detached worktree** от опубликованной ветки рядом с текущим checkout. Код в main, рабочем дереве Stage 12 и оригинальной ветке не менять. Сначала проверить, что относительный путь `../emi-addons` из нового worktree ведёт к существующим артефактам; для полного `build` скрипт собирает шесть уже существующих модулей из JAR.
2. Зафиксировать SHA worktree, SHA установленного SEMI и точные версии Java, Minecraft, NeoForge и DE Stage 12; проверить координату `dev.emi:emi-neoforge:1.1.24-semi151a6c88+26.1.2` в обычном `mavenLocal()` на DE (и API JAR). Не менять прокси, Gradle wrapper, ModDev или настройки репозитория ради прогона.
3. Из чистого worktree, с правильным `JAVA_HOME`:
   ~~~bash
   java -version && javac -version
   git rev-parse HEAD && git status --short
   bash scripts/test-draconic-insight.sh
   ./gradlew clean compileJava --no-daemon --no-configuration-cache --console=plain
   ./gradlew build --no-daemon --no-configuration-cache --console=plain
   bash scripts/audit-jar.sh
   python3 scripts/audit-release.py
   sha256sum build/libs/emi-compendium-0.2.1-26.1.2-neoforge.jar
   ~~~
4. Вернуть SHA, exit codes, первую причину ошибки или SHA-256 JAR. Продолжить только по [чек-листу](MANUAL_QA_CHECKLIST.md) после отдельного разрешения на клиентский прогон; этим заданием клиент не запускать, ничего не пушить и не сливать. HEAD публикации проверяется по GitHub ref и отчёту доставки, а не записывается рекурсивно в собственный commit.
