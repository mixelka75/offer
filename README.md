# Оффер

[Скачать APK](https://github.com/mixelka75/offer/releases/latest) · [Видео с Android 14](https://github.com/mixelka75/offer/releases/download/v0.2.0/offer-demo.mp4) · [Сервер](https://github.com/mixelka75/offer-backend) · [Сборки](https://github.com/mixelka75/offer/actions/workflows/android.yml)

В «Оффере» можно порепетировать собеседование по своему резюме. Выберите вакансию, приложите резюме и ответьте на вопросы в чате. После беседы приложение покажет, какие ответы стоит уточнить. У каждого совета можно посмотреть, на какую часть разговора или резюме он опирается.

Например, студент написал, что сделал поиск в приложении с расписанием. На собеседовании его спросили, как он проверял поиск. Оказалось, что после очистки строки студент проверил, вернулись ли на экран все занятия выбранной группы. Это уже конкретный пример для раздела «Опыт».

## Как попробовать

В гостевом режиме откройте «Работы» и введите Git. Из 36 учебных вакансий останутся три. В карточке «Стажёр-разработчик» можно посмотреть требования к кандидату без опыта. В «Резюме» есть 24 примера для разных профессий. Каталог доступен без сети.

Для тренировки войдите в аккаунт и сохраните свою версию резюме. Можно заполнить анкету или импортировать PDF, DOCX или TXT размером до 5 МБ. Проверьте текст и подтвердите факты. Затем откройте вакансию и нажмите «Пробный отклик и HR». Беседа останется связана с этой версией резюме, даже если позже вы её отредактируете.

Работодатель не получает сообщений из приложения. Для настоящих откликов есть отдельный журнал. Подбор профессий, вопросы на собеседовании и разбор ответов требуют связи с сервером.

## Интерфейс

[Макеты Android](https://www.figma.com/design/1oKQtXZEvSUGxMTRr5jwwH/Offer?node-id=27-1488) · [Пройти тренировку](https://www.figma.com/proto/1oKQtXZEvSUGxMTRr5jwwH/Offer?page-id=24-931&node-id=27-1488&starting-point-node-id=27-1488&scaling=scale-down) · [Карты, компоненты и прототип без сети](docs/design/)

В отдельном [макете будущей версии](https://www.figma.com/design/1oKQtXZEvSUGxMTRr5jwwH/Offer?node-id=26-157) можно [попробовать голосовой ответ](https://www.figma.com/proto/1oKQtXZEvSUGxMTRr5jwwH/Offer?page-id=24-932&node-id=26-157&starting-point-node-id=26-157&scaling=scale-down). В приложении собеседование пока проходит в текстовом чате.

## Запуск на эмуляторе

Для сборки нужны JDK 17 и Android SDK 35. Установить приложение можно на Android 8.0 и новее. Для локальной работы с аккаунтами запустите PostgreSQL и API по [инструкции сервера](https://github.com/mixelka75/offer-backend#readme). Ключ OpenRouter остаётся на сервере.

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n ru.offer.app/.MainActivity
```

Эмулятор обращается к `http://10.0.2.2:8080`. Для физического телефона выполните `adb reverse tcp:8080 tcp:8080` и укажите `http://127.0.0.1:8080` в профиле. Адрес можно менять только в отладочной версии.

Для [замера плавности](docs/performance.md) мы использовали вариант `phone` с R8 и отладочной подписью. Он устанавливается поверх локальной debug-сборки и по умолчанию подключается к `https://offer.mxl.wtf`.

```bash
./gradlew :app:assemblePhone
adb install -r app/build/outputs/apk/phone/app-phone.apk
```

## Где искать код

| Задача | Файлы в [ru.offer.app](app/src/main/java/ru/offer/app) |
| --- | --- |
| Переходы между экранами и формами | `ui/Navigation.kt`, `ui/AppPages.kt`, `ui/AppSheets.kt` |
| Состояние экранов, отправка и повтор запроса | `ui/OfferViewModel.kt` |
| Контракт API, модели, хранение сессии и черновиков | `data/` |
| Экран интервью и разбор ответов | `ui/screens/InterviewScreen.kt`, `ui/screens/ReportScreen.kt` |
| Чтение данных версии 0.1 | `legacy/LegacyData.kt` |

При сохранении клиент отправляет номер ревизии. Если данные уже изменились на другом устройстве, приложение оставляет черновик в редакторе. Для обновления данных нажмите кнопку со стрелкой на главной.

## Проверки и выпуск APK

```bash
./gradlew spotlessCheck :app:testDebugUnitTest :app:lintDebug :app:assembleRelease
```

Для исправления форматирования есть `./gradlew spotlessApply`. Проверку экспорта PDF на запущенном эмуляторе запускает `./gradlew :app:connectedDebugAndroidTest`.

После каждого пуша в `main` [GitHub Actions](.github/workflows/android.yml) запускает проверки и собирает APK. В отдельном задании проверяются имя пакета и версия. Затем APK подписывается, сертификат сверяется с версией 0.2.0, а в [Releases](https://github.com/mixelka75/offer/releases) появляются APK и файл SHA-256. Вручную тот же процесс можно запустить из Actions для ветки `main`. Отправка в RuStore выполняется отдельно.

Для запуска с номером N версия равна `0.2.N`, а `versionCode` равен N + 2. Чтобы повторить сборку, возьмите соответствующий тег и укажите номер, например `./gradlew :app:assembleRelease -PofferPatch=1`. Для подписи на GitHub используется окружение `android-release`. Локально Gradle читает `~/.config/offer-android/keystore.properties`. Без этого файла получится неподписанный release APK.

Запись и снимки в курсовой относятся к [версии 0.2.0](https://github.com/mixelka75/offer/releases/tag/v0.2.0).

## Команда

Максим Хвостов разработал Android-приложение. Арман Беняминян написал сервер на Go и спроектировал базу данных. Мария Басынина работала над сценариями и макетами интерфейса.
