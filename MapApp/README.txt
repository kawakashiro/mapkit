MAPAPP — Android Studio / Kotlin / Yandex MapKit

КАК ЗАПУСТИТЬ
1. Распакуйте архив в обычную папку (не открывайте проект прямо из ZIP).
2. В Android Studio выберите File → Open и укажите папку MapApp — ту, где лежат settings.gradle.kts и gradlew.bat.
3. Дождитесь Gradle Sync. При первом запуске Gradle 8.7 и зависимости MapKit скачаются автоматически, поэтому нужен интернет.
4. Убедитесь, что установлен Android SDK Platform 34. Если Android Studio предложит установить компоненты SDK — согласитесь.
5. Запустите на эмуляторе или телефоне с Android 8.0 (API 26) или новее.

В ПРОЕКТЕ
- Полный Yandex MapKit SDK 4.45.0 (вариант full, включает поиск).
- Ключ MapKit, который вы прислали, уже прописан в MainActivity.kt.
- Поиск адреса, добавление маркеров нажатием на карту, линия и расстояние между двумя последними точками, очистка.
- Gradle Wrapper 8.7 для Windows (gradlew.bat) и macOS/Linux (gradlew).

ВАЖНО
Первый Gradle Sync требует интернет: Android Studio скачает Gradle, Android Gradle Plugin, Kotlin Plugin и MapKit. Ключ должен быть активирован в кабинете Яндекса и иметь доступ к MapKit Search. Актуальная документация Яндекса указывает Android API 26+ как минимальную поддерживаемую версию.

Если Gradle Sync завершился успешно, нажмите зелёный ▶ Run.
