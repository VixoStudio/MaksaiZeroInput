# Maksai Zero Input

**Maksai Zero Input** — клиентский Fabric-мод для **Minecraft 1.21.10–1.21.11** (Java 21) для минимальной задержки ввода: raw mouse motion, субкадровый опрос ввода, предпросчёт рейкаста перед атакой, SnapTap/SOCD, нулевая задержка прыжка и атаки, мгновенная камера/FOV и TCP_NODELAY.

> **Maksai Zero Input** is a client-side Fabric mod for **Minecraft 1.21.10–1.21.11** (Java 21) that reduces input latency: raw mouse motion, sub-frame input polling, pre-attack raycast, SnapTap SOCD, zero jump delay, zero attack penalty, instant camera/FOV and TCP_NODELAY. It activates automatically — no server installation needed.

## Возможности

- **Raw mouse motion + субкадровый опрос ввода:** ввод мыши и клавиатуры обрабатывается чаще одного кадра, камера реагирует быстрее.
- **SnapTap / SOCD:** при одновременном нажатии встречных клавиш (`A` + `D` или `W` + `S`) ввод не «залипает» — идеальные контрстрейфы.
- **Нулевая задержка прыжка и атаки:** предпросчёт рейкаста перед действием и снятие штрафа за атаку.
- **Мгновенная камера и FOV:** плавное обновление высоты глаз и угла обзора без запаздывания.
- **TCP_NODELAY:** отключение алгоритма Нейгла для исходящих пакетов (меньше сетевых лагов).
- **Работает без API и настроек:** активируется сам при запуске; в лог пишется строка `Activated!`.
- **Только клиент:** на сервере ничего устанавливать не нужно; Fabric API не требуется.
- **Мульти-версионная сборка:** Minecraft **1.21.11** и **1.21.10** из одних исходников.

## Установка

1. Установите Fabric Loader для Minecraft 1.21.10 или 1.21.11.
2. Положите подходящий jar в папку `mods`.
3. Запустите игру — мод активируется автоматически (в логе `Activated!`).

## Сборка

```powershell
# Все поддерживаемые версии (1.21.11, 1.21.10) -> release/
powershell -ExecutionPolicy Bypass -File .\build-all.ps1

# Одна версия
.\gradlew.bat clean build -Pmc=1.21.11
```

## English

**Maksai Zero Input** is a client-side Fabric mod for Minecraft 1.21.10–1.21.11 focusing on lower input latency: raw mouse motion, sub-frame polling, pre-attack raycast, SnapTap SOCD, zero jump delay, zero attack penalty, instant camera/FOV and TCP_NODELAY. It works out of the box, needs no API keys and has no server component. Files: `maksazeroinput-1.0.0.jar` (1.21.11) and `maksazeroinput-1.0.0-mc1.21.10.jar` (1.21.10).

## Автор и лицензия / Author & License

- **Автор / Author:** VixoStudio
- **Лицензия / License:** [MIT](LICENSE) — Copyright (c) 2026 VixoStudio
- **Discord (баги и идеи / bugs & ideas):** https://discord.gg/ChRFmkpjKT
- **Исходники / Source:** https://github.com/VixoStudio/MaksaiZeroInput
