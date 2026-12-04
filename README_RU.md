# Лабораторная работа №14 — MVVM, тестирование, индивидуальный вариант «Список задач»

## Запуск в Android Studio
1. File → Open → выбрать папку `Lab14Mvvm_variant_Todo` (папку, где лежит `settings.gradle.kts`).
2. Gradle JDK: **JDK 21**; проект использует **AGP 8.7.3 / Gradle 8.9 / Kotlin 2.0.21**.
3. Gradle Sync; затем конфигурация **app** → Run на эмуляторе Pixel 7.
4. На главной странице: журнал RSSI (добавить -65, -83, -72), «Список задач — MVC», «Список задач — MVVM».
5. Сделать снимки обоих экранов задач с одинаковым текстом «Подготовить отчёт» и сравнить поведение при повороте.

## Отсутствие gradlew.jar в архиве
В поставке есть `gradle/wrapper/gradle-wrapper.properties`, но **не включён бинарный `gradle-wrapper.jar`**. Android Studio при открытии может использовать Gradle из своих средств. Для команд `./gradlew` в терминале сгенерируйте wrapper из локального Gradle или используйте **панель Gradle** в Android Studio.

## Запуск тестов из Android Studio
* Локальные: правый клик на `app/src/test` → Run 'Tests in ...'. Или Gradle Tasks → verification → `testDebugUnitTest`.
* Инструментальные: запустить Pixel 7; правый клик на `app/src/androidTest` → Run. Либо Gradle Tasks → `connectedDebugAndroidTest`.
* Через терминал **после создания wrapper**: `gradlew.bat testDebugUnitTest connectedDebugAndroidTest`.
* В отчёт вставить реальные скриншоты зелёных результатов тестов и лог `Lab14VM` до и после поворота.

## Проверка StateFlow и поворота
1. В Logcat ввести `tag:Lab14VM`, записать ID первого экземпляра ViewModel.
2. Повернуть Pixel 7 несколько раз (Quick Settings → Auto-rotate или кнопка поворота в эмуляторе).
3. Сравнить ID: для серии обычных пересозданий Activity запись init не должна повторяться; при полном завершении Activity и запуске нового экземпляра она появится снова.
4. Добавить 3 измерения и убедиться, что после поворота они в списке.

## Где искать файлы
* `data/` — Entity/DAO/Room/Repository.
* `domain/MathUtils.kt` — вычисления и фильтр.
* `ui/MeasurementViewModel.kt` — StateFlow, события и ошибка.
* `ui/MeasurementFragment.kt` — UI, repeatOnLifecycle; DAO отсутствует в UI.
* `todo/` — две отдельные реализации «Списка задач».
* `src/test` — JUnit и fake Repository.
* `src/androidTest` — Room in-memory и Espresso.

## Что подтверждено, а что нет
Код подготовлен и структурирован по методичке. Фактическая компиляция/запуск на Android в среде создания проекта не проводились. Результаты тестов и скриншоты не вымышлены: их надо собрать в Android Studio.

## Важные ограничения
* Миграция Room 1→2 не реализована, потому что база в данном проекте изначально версии 1; это факультативное требование.
* Модули Camera, Audio, Location, Storage, Permissions описаны архитектурно без реализации функций камеры и микрофона.
* Демонстрационный MVC-список хранится в памяти Activity и теряется при пересоздании; MVVM-список сохраняется при повороте, но не после полной остановки процесса. Это намеренный учебный контраст.
