# Комфорт-карта

Android-приложение для поиска комфортной городской среды: туалеты, скамейки, пеленальные столы и другие точки рядом с пользователем.

Учебный проект, версия **1.0.0** (MVP).

## Скриншоты

| Карта | Поиск | Маршрут | Профиль |
|---|---|---|---|
| ![Карта](docs/screenshots/map.png) | ![Поиск](docs/screenshots/search.png) | ![Маршрут](docs/screenshots/route.png) | ![Профиль](docs/screenshots/profile.png) |

## Возможности

- Карта с точками рядом и синей точкой геопозиции (osmdroid).
- Фильтр по типам точек и быстрые атрибуты.
- Поиск по тексту (разбор запроса на сервере) и быстрый поиск «Хочу в туалет».
- Карточка точки с кнопкой «Построить маршрут».
- Добавление точки (MVP: точка сохраняется локально, на сервер пока не отправляется).
- Экран маршрута в виде схемы с режимом «С коляской» (расчет пути пока не выполняется).
- Профиль пользователя.
- Кэш точек в локальной базе Room (`comfort_map.db`), работа при слабом интернете.

## Технологии

| Область | Что используется |
|---|---|
| Язык и UI | Kotlin, Jetpack Compose, Material 3 |
| Архитектура | Модули `app`, `presentation`, `domain`, `data`, `di`; MVVM |
| DI | Hilt |
| Сеть | Retrofit, Gson |
| Локальные данные | Room |
| Карта | osmdroid |
| Тесты | JUnit, Compose UI Test, Hilt Testing, Kover |
| Качество кода | ktlint |

Минимальная версия Android: 7.0 (API 24). Целевая: API 37.

## Требования

- Android Studio (актуальная стабильная версия).
- JDK, который идет в составе Android Studio (JBR).
- Android SDK.
- Android-устройство или эмулятор для запуска и UI-тестов.

## Как запустить

1. Клонируйте репозиторий:
   ```bash
   git clone https://github.com/Muenme/MyMap.git
   ```
2. Добавьте ключи API в файл `local.properties` в корне проекта. Имена свойств смотрите в `app/build.gradle.kts`. Значения в репозиторий не коммитятся:
   ```properties
   TWO_GIS_KEY=***
   ```
3. Откройте проект в Android Studio.
4. Выполните `Build → Clean Project`, затем `Run`.

## Сборка release

1. Создайте keystore вне репозитория:
   ```bash
   keytool -genkeypair -v -keystore <путь>/comfort-release.jks -alias comfort -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Добавьте в `local.properties` свойства подписи (значения вводите сами):
   ```properties
   RELEASE_STORE_FILE=<путь к keystore>
   RELEASE_STORE_PASSWORD=***
   RELEASE_KEY_ALIAS=comfort
   RELEASE_KEY_PASSWORD=***
   ```
3. Соберите APK:
   ```bash
   ./gradlew assembleRelease
   ```
   Файл появится в `app/build/outputs/apk/release/`.

Keystore и пароли не публикуйте. Потеря keystore означает невозможность обновлять приложение с той же подписью.

## Тесты и проверки

```bash
./gradlew :domain:test :presentation:testDebugUnitTest   # юнит-тесты
./gradlew :app:connectedDebugAndroidTest                 # UI-тесты (нужно устройство или эмулятор)
./gradlew :domain:koverVerify :presentation:koverVerify  # пороги покрытия
./gradlew ktlintCheck                                    # проверка стиля
```

Пороги покрытия по строкам: 80 % для `domain` и 60 % для `presentation`. В `presentation` исключены сгенерированный код Hilt и Compose-экраны, которые проверяются UI-тестами.

## Установка готового APK

1. Откройте страницу релиза: [github.com/Muenme/MyMap/releases/tag/v1.0.0](https://github.com/Muenme/MyMap/releases/tag/v1.0.0)
   или отсканируйте QR-код:

   ![QR-код на релиз](docs/qr-release.png)

2. Скачайте `comfort-map-1.0.0.apk`.
3. На телефоне разрешите установку из этого источника и установите APK.

## Известные ограничения

- Маршрут показан схемой. Расчета пути по дорогам пока нет.
- Добавленные точки сохраняются только на устройстве, на сервер не отправляются.
- На экране «Поиск» при отказе в геопозиции нет кнопки «Разрешить доступ», как на карте.
- Ключи API попадают в APK через `BuildConfig`. Для MVP это допустимо: ключи ограничены в кабинете провайдера по package name и SHA-256 сертификата.
- Тесты отказа в геопозиции проверяют реакцию экрана, системный диалог Android не тестируется.

## Документация

- [CHANGELOG](CHANGELOG.md) — история версий.
- Требования, архитектура и тест-кейсы: `docs/` (ссылки добавляются по мере готовности файлов).