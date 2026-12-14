# Draconic Insight: аудит REFERENCE_ONLY

Дата: 2026-12-14. [Draconic Insight, 4786f6c](https://github.com/tassis/draconic-insight/tree/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7), `0.2.0`: Minecraft 1.21.1, Java 21, NeoForge минимум 21.1.228 (сборка 21.1.249), Draconic Evolution **3.1.4.633** по TOML. Это не готовый мод для Minecraft 26.1.2. [Modrinth DE](https://modrinth.com/mod/draconic-evolution/versions), [файлы CurseForge](https://www.curseforge.com/minecraft/mc-mods/draconic-evolution/files/all) и [ветки официального репозитория DE](https://github.com/Draconic-Inc/Draconic-Evolution/branches) не подтвердили целевую сборку: прямой запрос Modrinth API для NeoForge и 26.1/26.1.1/26.1.2 вернул пустой список. Это не исключает частный порт. Minecraft, Gradle и Maven не запускались.

## Функции донора

| Интерфейс | Действительно реализовано | Ограничения |
|---|---|---|
| Инвентарный tooltip | Девять кристаллов (3 вида × 3 уровня): уровень, ёмкость, лимит связей; дополнительная строка дальности по Shift. Binder получает подсказки для связывания/очистки. | Статический каталог выделен отдельно от мира. |
| JEI | Страницы информации по Relay, Direct I/O, Wireless и Binder через `addItemStackInfo`. Справка показывает тип/уровень, ёмкость, дальность, лимиты связей и дополнительные пределы ввода/вывода там, где они есть. | Не добавляет рецепты Fusion, не меняет прогрессию. В EMI только через JEMI, если мост переносит тип информации; нативного EMI-плагина в доноре нет. |
| Jade, кристаллы | Фактическая энергия/максимум, число/лимит связей, режим Direct/Wireless, число/лимит Wireless-получателей; недавний поток сети и wireless отдельными опциями. | Кристаллы и поток выключены по умолчанию. Сумма неотрицательных по-связных значений не является знаковым балансом всей сети. |
| Jade, Energy Core / Pylon | Core: валидность структуры и стабилизаторов, запас энергии и ёмкость, включая unlimited. Pylon: режим, валидность, связь и данные Core, если он доступен в загруженном чанке. | Энергия Core передаётся строкой; не сводить её к `int` или `long`. Не подтягивать чанки ради подсказки. |
| Jade, Fusion Core / Injector | Core: идёт ли крафт, прогресс 0–1, количество инжекторов и занятых мест. Injector: наличие связи, предмет в слоте, заряд, требуемая энергия и предел заряда. | В регистрации Jade четыре типа устройств плюс кристаллы. **У реактора нет live-провайдера**: реактор разобран в обучении. |
| Patchouli / Ponder | Опциональный крафтимый справочник: прогрессия, оборудование, сети, хранилища, Fusion, реактор. 18 схем Patchouli на локаль. 19 Ponder-сцен: ядра T1–T8, стабилизаторы, пилон, Fusion, кристаллы, спавнер, гейты и реактор. | Сцены учат настройке, не симулируют живую сеть. Ponder 1.0.82 и Flywheel 1.0.6 поставляются Jar-in-Jar; Patchouli не обязателен. |

### Справочные числа именно донора (DE 3.1.4.633)

| Уровень | Ёмкость | Радиус (блоки) | Связи Relay / Direct I/O / Wireless | Wireless-получатели | Лимит Wireless на получателя/операцию до остальных ограничений |
|---|---:|---:|---:|---:|---:|
| Draconium | 4 000 000 | 32 | 8 / 2 / 4 | 16 | 32 000 |
| Wyvern | 16 000 000 | 64 | 16 / 3 / 8 | 32 | 128 000 |
| Draconic | 64 000 000 | 127 | 32 / 4 / 16 | 64 | 512 000 |

Статический предел Direct I/O в каталоге равен ёмкости уровня; у Relay нет отдельного лимита внешнего endpoint в карточке. Это **не** гарантия фактической пропускной способности или цифры для 26.1.2. Целевые ID и значения выводить из точной версии или подтверждённого артефакта, а не из этой таблицы.

## Что уже закрыто и что имеет смысл добавить

- **DE:** собственный HUD уже показывает заряд/вместимость (и процент), связи, I/O-режим и Wireless-получателей. Есть внутриигровой интерфейс кристаллов с данными о потоке для связей/приёмников. Это подтверждает [группа классов энергосети DE](https://github.com/Draconic-Inc/Draconic-Evolution/tree/6251e32bc93eb4bfcd910236ec1eaa6546516229/src/main/java/com/brandon3055/draconicevolution/blocks/energynet). Дополнительно DE сам регистрирует категорию Fusion и передачу рецептов в [DEJEIPlugin](https://github.com/Draconic-Inc/Draconic-Evolution/blob/6251e32bc93eb4bfcd910236ec1eaa6546516229/src/main/java/com/brandon3055/draconicevolution/integration/jei/DEJEIPlugin.java). В профиле **без JEI/JEMI** такая регистрация сама по себе не создаёт Fusion-категорию. На 26.1.2 проверять отдельно.
- **Jade:** в ветке [26.1-neoforge](https://github.com/Snownee/Jade/tree/fc5ab4f457933418b1a459ebf18e5f6647d6da96/src/main/java/snownee/jade/addon/universal) уже есть общий провайдер энергии через поддерживаемый API. Закрывает общий индикатор, **если** конкретный блок его экспонирует. Это не подтверждает чтение OP Core произвольной величины или диагностику параметров DE: структура, связь, режим, причины остановки. Эти строки проверять на точном профиле и не дублировать.
- **EMI Compendium:** в публичном [main d980188](https://github.com/MehanikTMYT/EMI-Compendium/tree/d980188859a378e2d927d69f531f7bddb03f4c84) список модулей пуст, Jade значится в scope. В [feature/beacons-conduits @ 7cfe16a](https://github.com/MehanikTMYT/EMI-Compendium/blob/7cfe16a2498db30b530da9615ea79d44feca8327/src/main/java/ru/mehtm/emicompendium/module/CompendiumModules.java) подключены маяк/кондуит, профессии, эффекты, разведение и кузнечные шаблоны, но не DE. Есть готовый паттерн отключения дублей. Публичный main не считать равным рабочей ветке или составу установленной сборки.
- **Что остаётся уникальным для целевого профиля:** нативная справка EMI для предметов DE без открытия мира и без JEI, плюс отдельная диагностика конкретных причин в Jade при подтверждённой необходимости. Точный инвентарь приватной сборки и покрытие сторонними портами не проверялись.

## Источники и права

[MIT, Copyright 2026 Tassis](https://github.com/tassis/draconic-insight/blob/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7/LICENSE): при копировании существенных частей сохранять copyright и разрешительный текст. Отдельные [уведомления Ponder/Flywheel](https://github.com/tassis/draconic-insight/blob/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7/THIRD_PARTY_NOTICES.md) относятся к их вложенным библиотекам; лицензия донора не переоформляет чужие ассеты. В этом исследовании не переносились код, переводы, модели, NBT, текстуры, схемы или JAR.

Сверено по [исходникам донора](https://github.com/tassis/draconic-insight/tree/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7/src/main/java/dev/tassis/draconicinsight), в том числе `CrystalInformation`, `CrystalInfoCatalog`, `CrystalTooltipHandler`, `DraconicJadePlugin`, `CrystalServerDataProvider`, `FacilityServerDataProvider`, `CrystalInfoRegistration`, а также [build.gradle](https://github.com/tassis/draconic-insight/blob/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7/build.gradle), [TOML](https://github.com/tassis/draconic-insight/blob/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7/src/main/templates/META-INF/neoforge.mods.toml) и [документации сцен](https://github.com/tassis/draconic-insight/blob/4786f6c4b19eb0154c3a1859258b37fd68e9f1f7/docs/tutorials.md). DE, Brandon’s Core и CodeChicken Lib участвуют в окружении донора; опциональные точки входа используют API JEI, Jade, Patchouli и Ponder/Flywheel; JEMI не требуется для самого донора.
