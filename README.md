# naBUDE — Етап 1 (Project Foundation + UI Foundation)

Статус: код написано, але **НЕ компілювався і НЕ тестувався** (в середовищі генерації немає мережі/Android SDK).
Перша збірка в Android Studio може показати помилки компіляції — надішліть їх, я виправлю.

## Як зібрати
1. Android Studio Ladybug (2024.2) або новіша, JDK 17.
2. File → Open → папка `naBUDE`. Дочекайтесь Gradle Sync (Studio сама створить gradle wrapper; або виконайте `gradle wrapper --gradle-version 8.9`).
3. Debug APK: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/`.
4. Release APK (підписаний): створіть keystore, додайте в корінь `keystore.properties`:
       storeFile=my-release.jks
       storePassword=...
       keyAlias=...
       keyPassword=...
   Потім `./gradlew assembleRelease`. Без цього файлу release збереться непідписаним.
5. Unit-тести: `./gradlew testDebugUnitTest`.

## Іконка
Встановлено вашу оригінальну іконку (adaptive icon на чорному тлі, логотип займає ~68% полотна, щоб його не обрізала маска). Той самий логотип показаний у шапці Home та на splash-екрані.

## Що вже працює (за кодом)
- 5 розділів + нижня навігація зі збереженням стану, анімації переходів (вимикаються в Settings)
- Home: реальні дані пристрою, лічильники з Room, остання активність
- Presets: створення, пошук, фільтр за типом, видалення з підтвердженням (Room)
- Device: реальні дані Android; якщо недоступно — «Недоступно»
- Settings: тема (System/Dark), мова (uk/en), анімації, три рівні скидання з підтвердженням (DataStore)

## Свідомо ще не зроблено (наступні етапи)
Sensitivity / HUD / Graphics / Game Profiles (Етап 3, на екрані Tools показані як «Скоро»),
редагування/дублювання пресетів, JSON імпорт/експорт, backup (Етап 4), ліцензії та політика конфіденційності (Етап 6),
UI-тести (Етап 7). Сутності Room поки лише GameProfile і Preset; решта додається в Етапі 3 з міграціями.
