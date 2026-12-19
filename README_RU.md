# CHAOS CLIENT

**Один клиент. Три изолированные версии Minecraft.**

Chaos Client — Fabric-клиент с отдельными сборками для каждой версии игры. Существующая основа Minecraft 26.1.2 сохраняется; Minecraft 1.19.0 и 26.4 находятся в отдельных Gradle-проектах.

> Успешная CI-сборка подтверждает компиляцию и упаковку JAR. Она не доказывает, что функции правильно работают в игре. Игровая проверка — отдельный обязательный этап.

## Текущий статус сборок

Общий workflow `.github/workflows/ci.yml` независимо собирает каждую версию с её собственной версией Java/Gradle и загружает отдельный JAR-артефакт.

| Версия | Состояние исходников | Последняя подтверждённая сборка |
|---|---|---|
| **Minecraft 26.1.2** | Существующий клиент с 17 модулями; Freecam, InvMove-подобное движение, мини-карта/полноэкранная карта, метки, исследованные участки и трекер контейнеров находятся в `work/multiversion-foundation`. | **Успешно** — [CI run 49427766809](https://github.com/Senpauwka/ChaosClient/actions/runs/49427766809), артефакт `chaos-client-minecraft-26.1.2` (ID `16825698930`). |
| **Minecraft 1.19.0** | Точная legacy-цель; отдельный проект с 17 соответствующими классами модулей, Freecam, InvMove, картой, метками, исследованными участками, Shulker Access/Peek и трекером контейнеров. | **Успешно** — [CI run 49427766809](https://github.com/Senpauwka/ChaosClient/actions/runs/49427766809), артефакт `chaos-client-minecraft-1.19.0` (ID `16827452618`). |
| **Minecraft 26.4** | Изолированный фундамент: Coordinates, Direction, Freecam, InvMove, мини-карта/полноэкранная карта, метки, исследованные участки, Shulker Access/Peek и Container Tracker. До полной сопоставимости ещё далеко. | **Успешно** — [CI run 49427766809](https://github.com/Senpauwka/ChaosClient/actions/runs/49427766809), артефакт `chaos-client-minecraft-26.4` (ID `16825923835`). |

Все три версии прошли независимую компиляцию и упаковку. **Ни одна пока не отмечена как проверенная в игре или готовая к релизу.** Текущая работа ведётся в ветке `work/multiversion-foundation`; в `main` она не слита.

## Точные версии и инструменты

| Minecraft | Java | Fabric Loader | Fabric API |
|---|---:|---:|---:|
| **1.19.0** (не 1.19.1 и не 1.19.2) | 17 | 0.14.9 | 0.58.0+1.19 |
| **26.1.2** | 25 | 0.19.5 | 0.155.3+26.1.2 |
| **26.4** | 25 | 0.20.1 | 0.169.4+26.4 |

У каждой версии собственный Gradle-проект и адаптеры под её Minecraft/Fabric API. Нельзя бездумно переносить несовместимые вызовы API между версиями.

## Сопоставимость функций

- **26.1.2:** 17 зарегистрированных модулей — AutoShield, ProjectileAim, TriggerBot, AutoJump, AutoSprint, WaterWalk, MomentumRoll, WallCling, ChatMacro, Freecam, AutoTool, Coordinates, Direction, Scaffold, ShulkerPeek, Minimap и ContainerTracker. InvMove-подобное движение встроено в настройки клиента.
- **1.19.0:** соответствующие версии всех 17 модулей, собственные адаптеры карты и трекера, InvMove-подобное движение и отдельный экран Shulker Access.
- **26.4:** реализованы и зарегистрированы все 17 модулей из набора 26.1.2: AutoShield, ProjectileAim, TriggerBot, AutoJump, AutoSprint, WaterWalk, MomentumRoll, WallCling, ChatMacro, Freecam, AutoTool, Coordinates, Direction, Scaffold, ShulkerPeek, Minimap и ContainerTracker. InvMove вынесен в дополнительный отдельный модуль. Также присутствуют категорийный ClickGUI, переключение модулей, экран настроек, Shulker Access и сбор наблюдений Seed Analysis. Остались проверка полного соответствия поведения модулей, игровые испытания и реализация генерации кандидатов/решателя Seed Analysis. Ни одна версия пока не считается проверенной в игре.

## Следующие этапы

1. Довести 26.4 до сопоставимости по модулям и перенести ClickGUI, сохраняя успешную сборку после каждой группы функций.
2. Реализовать локальный Seed Analysis после независимой проверки точных данных генерации и тестовых сидов для каждой версии.
3. Продолжить согласованную дорожную карту Morph и троллинговых функций — это отдельный большой этап, не входящий в текущие 17 модулей.
4. Провести игровые проверки Freecam, InvMove, карт, меток, исследования местности, истории контейнеров, Shulker Access/Peek, сохранения настроек и мультиплеера.
5. Собрать отдельный профиль Minecraft 1.19.0 + Fabric + OptiFabric + OptiFine в Legacy Launcher, не затрагивая существующий профиль пользователя.

## Документация

- [English README](README.md)
- [Матрица мультиверсии](docs/MULTIVERSION_COMPATIBILITY.md)
- [План переноса 26.4](docs/26.4_PORTING_PLAN.md)
- [Требования к функциям](docs/FEATURE_REQUIREMENTS.md)
- [Требования Seed Analysis](docs/SEED_ANALYSIS_REQUIREMENTS.md)
- [Исследование Seed Analysis](docs/SEED_ANALYSIS_RESEARCH.md)
- [Дорожная карта троллинговых функций](docs/TROLLING_FEATURE_ROADMAP.md)
- [Тест трекера 1.19](docs/CONTAINER_TRACKER_119_TEST_PLAN.md)
- [Тест трекера 26.1.2](docs/CONTAINER_TRACKER_2612_TEST_PLAN.md)
- [Тест трекера 26.4](docs/CONTAINER_TRACKER_264_TEST_PLAN.md)
- [Тест Freecam 1.19](docs/FREECAM_119_TEST_PLAN.md)
- [Тест Freecam 26.1.2](docs/FREECAM_2612_TEST_PLAN.md)
- [Тест Freecam 26.4](docs/FREECAM_264_TEST_PLAN.md)
- [Тесты мини-карты и исследования](docs/MINIMAP_EXPLORATION_TEST_PLAN.md)
- [Тест боевых модулей](docs/COMBAT_MODULES_TEST_PLAN.md)

## Правила сборки и выпуска

- Каждая версия Minecraft собирается независимо.
- Точная версия игры и совместимые зависимости обязательны.
- Успешная CI означает только успешную компиляцию и упаковку.
- Нельзя называть сборку проверенной в игре до запуска точной версии и прохождения чек-листа функций.
- Не публиковать релиз и не сливать изменения в основную ветку без необходимой проверки и согласования.
