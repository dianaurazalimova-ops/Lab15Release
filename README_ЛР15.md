# Лабораторная работа №15 — сборка релиза и защита проекта
**База:** ранее работающий Lab14Mvvm. **Индивидуальное задание №5:** network_security_config, запрет cleartext, проверка отсутствия ключей в репозитории.

## 0. Открытие
Открой папку `Lab15Release` через File → Open в Android Studio. Gradle JDK — JDK 21 (как в ЛР14), Compile/Target SDK 35. Выполни Gradle Sync. Архив не содержит `gradlew.bat` и `gradle-wrapper.jar`, поэтому задачи запускай из панели Gradle Android Studio, а не через отсутствующий `./gradlew`.

## 1. Что уже подготовлено в файлах
- `app/build.gradle.kts`: R8 + shrinkResources для release, versionCode=2, versionName=1.1, чтение ключа из `keystore.properties` только если все поля заполнены.
- `app/proguard-rules.pro`: без выдуманных широких keep-правил; добавляются только при реальном падении.
- `app/src/main/res/xml/network_security_config.xml`: `cleartextTrafficPermitted=false`.
- `AndroidManifest.xml`: применяет network_security_config, `usesCleartextTraffic=false`, `allowBackup=false`, подключает адаптивную иконку.
- `.gitignore`: исключает keystore.properties, *.jks и служебные файлы.
- `keystore.properties.example`: только шаблон, без действительных ключей.
- Исправлен отсутствующий `computeStats()` из первоначального архива ЛР14; обновлены Espresso/AndroidX Test до версии, на которой у тебя прошли 3 из 3 тестов на Pixel 7.

## 2. Собери unsigned release для проверки R8
Открой Gradle Tool Window → `app` → `Tasks` → `build` → `assembleRelease` (либо Run Gradle Task `:app:assembleRelease`). Сборка без `keystore.properties` создаёт НЕПОДПИСАННЫЙ release APK, его нельзя просто установить через ADB. При R8-ошибках смотри Build Output и `app/build/outputs/mapping/release/missing_rules.txt` (если файл появился). Не добавляй -keep без причины.

## 3. Создай настоящий keystore лично
Android Studio → Build → Generate Signed Bundle / APK → APK → Create new. Укажи путь ВНЕ папки проекта, например `C:/Users/User/secure-keys/lab15-release.jks`. Key alias: `lab15release`, срок действия 25+ лет. Пароли сохрани безопасно, не пересылай их в чат и не загружай на GitHub. Затем скопируй `keystore.properties.example` в `keystore.properties`, впиши реальные значения, убедись, что .gitignore исключает файл. Выполни Gradle Sync, `assembleRelease` и `bundleRelease` (панель Gradle). Альтернатива — Generate Signed Bundle/APK в IDE.

## 4. Убедись, что релиз запускается
Установи подписанный APK на Pixel 7 через Android Studio (Build APK(s) / `adb install -r путь-к-apk`), открой журнал, добавь RSSI -67, проверь статистику, фильтрацию, MVC и MVVM. Если приложение падает только в release, собери Logcat stacktrace и добавь только адресное keep-правило.

## 5. Сравни размеры
Debug: `app/build/outputs/apk/debug/app-debug.apk`. Release: `app/build/outputs/apk/release/`. Bundle: `app/build/outputs/bundle/release/`. В PowerShell можно измерить командой:
```powershell
Get-ChildItem app/build/outputs/apk/debug,app/build/outputs/apk/release,app/build/outputs/bundle/release -File | Select-Object Name,Length
```
Не сравнивай размер AAB как прямой размер установленного APK: на устройство доставляются сформированные bundletool split APK.

## 6. Профилирование
Memory: 10 поворотов экрана; сделай dump и сравни количество экземпляров `MainActivity` (должен отсутствовать устойчивый рост утечек), помни о GC. CPU: запиши системный trace при `Добавить`/переключении фильтра, укажи реальный top method по trace. Network: если не было обращений к сети, так и напиши, но только после проверки инструмента. Заполни `ПРОТОКОЛ_ИЗМЕРЕНИЙ_ЛР15.csv`.

## 7. Вариант 5 — безопасность
Открой `app/src/main/res/xml/network_security_config.xml`; проверь `false`. В Manifest проверь ссылку. Запусти PowerShell в папке проекта:
```powershell
powershell -ExecutionPolicy Bypass -File .\CHECK_SECRETS.ps1
```
После `git init` и `git add .` проверь `git status --short`, `git ls-files`, `git check-ignore -v keystore.properties release.jks`. Проверь историю, если раньше случайно коммитила ключи. Для работоспособности запрета cleartext можно проверить только на HTTP тестовом endpoint в контролируемом эксперименте; приложение не использует сеть, и достаточно проверки конфигурации и API NetworkSecurityPolicy на устройстве.

## 8. Публикация и защита
Шаблоны описания, Data Safety, 7-слайдовая структура и ответы на вопросы — в `ПУБЛИКАЦИЯ_И_ЗАЩИТА.md`. Получи реальные 4–6 скриншотов на телефоне/эмуляторе. Подпиши AAB и подготовь ссылку на свой репозиторий.

## 9. Git: тег v1.0 (как в задании)
```powershell
git init
git add .
git status --short
git commit -m "Lab15 release configuration and security"
git tag v1.0
```
Тег `v1.0` — в Git, а `versionName = "1.1"` — версия приложения; противоречия нет. Не выполняй commit, пока не убедишься, что секреты не попали в отслеживаемые файлы.

## Что реально выполнено и не выполнено
**Подготовлено в архиве:** конфигурация R8, network security, versioning, адаптивная иконка, код чтения signing properties, Git исключения, публикационный черновик, защита, проверочный скрипт.
**Требует запуска в твоей Android Studio:** сборка, реальное создание ключа, подписанные APK/AAB, размеры, heap dump, CPU trace, подтверждённые 4–6 скриншотов, Git repository и тег.
