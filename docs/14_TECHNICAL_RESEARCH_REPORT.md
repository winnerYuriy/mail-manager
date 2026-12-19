# Technical Research Report — Mail Manager

**Статус:** DRAFT
**Дата статусу:** 2026-12-19
**Версія:** 0.1
**Продукт:** Mail Manager
**Цільова платформа Beta 1:** Android

---

## 1. Призначення документа

Документ фіксує результати технічного дослідження за `prompts/01_TECH_RESEARCH.md`: що перевірено, які факти підтверджено, які рекомендації надано і що лишається неперевіреним.

Це не специфікація. Рішення власника записано в `docs/12_OPEN_DECISIONS.md`; у разі розбіжності пріоритет має `docs/12`.

Метод: веб-пошук і читання публічних сторінок станом на 2026-12-19. Вимірювань на пристроях, прототипів і запуску коду не було.

Дослідження проводиться поетапно:

| Етап | Тема | Стан |
|---|---|---|
| C | Фонова робота Android, IMAP IDLE | Виконано (розділ 2) |
| A | Технологія та інтерфейс | Виконано (розділ 3) |
| B | Бібліотеки IMAP/POP3 | Виконано (розділ 4) |
| Безпека і дані | Room, SQLCipher, Keystore | Виконано (розділ 5) |
| Прототип | Вимірювання IDLE, батареї, бібліотек, шифрування | Не виконано |

---

## 2. Етап C: фонова робота Android і IMAP IDLE

> **Примітка про актуальність.** Звіт складено до рішень DEC-006 і DEC-007 (періодична перевірка за замовчуванням, IDLE за вибором, до 3 акаунтів, ліміт 20 акаунтів). Початкове формулювання питань (30 IDLE-з'єднань) збережено як є; висновки щодо Android лишаються чинними. Затверджена модель — у `docs/12_OPEN_DECISIONS.md` (DEC-006, DEC-007) та `docs/07_SYNC_AND_CONNECTIONS.md`.

### 2.1. Підтверджені факти

| # | Факт | Джерело |
|---|---|---|
| F1 | IDLE слід перезапускати щонайменше кожні 29 хв, бо сервер може відключити неактивного клієнта | RFC 2177 §3, RFC 9051 §6.3.13 |
| F2 | IDLE повідомляє про зміни у вибраній скриньці; для нас 1 акаунт = 1 з'єднання (INBOX, DEC-029). «Одна скринька на з'єднання» — висновок із тексту RFC, прямо там не сказано | RFC 2177, RFC 9051 |
| F3 | У Doze система обмежує мережу і CPU; застосунки з виключенням з оптимізації батареї можуть користуватися мережею і partial wake lock | Doze and App Standby |
| F4 | Google радить не запускати foreground service лише для обходу idle-обмежень; правила Google Play обмежують запит виключення з оптимізації. Наш канал — GitHub (DEC-027), тож правила Play нас прямо не стосуються | Doze and App Standby |
| F5 | В Android 15 foreground service типу `dataSync` обмежений 6 годинами на добу; для постійного IDLE не підходить | FGS timeouts |
| F6 | Застосунок, що цілиться в Android 15, не може запустити `dataSync` з `BOOT_COMPLETED`; `specialUse` можна. Він вимагає в маніфесті властивість з описом сценарію і «може бути обмежений» | FGS types A15, ServiceInfo |
| F7 | Thunderbird for Android реалізує push як IMAP IDLE через foreground service («Waiting for new emails»); push у них вимкнено за замовчуванням через батарею | Thunderbird KB, issues #7736, #11415 |
| F8 | FairEmail працює так само через foreground service і просить виключення з оптимізації батареї | FairEmail FAQ 1, 2, 39 |
| F9 | Періодичні задачі WorkManager — не частіше ніж раз на 15 хв, можуть відкладатися через Doze | PeriodicWorkRequest |
| F10 | Точні будильники (`SCHEDULE_EXACT_ALARM`) для нових встановлень заборонені за замовчуванням; `USE_EXACT_ALARM` — лише для календарів і будильників | Exact alarms A14 |
| F11 | Після Force Stop застосунок у stopped state: будильники, задачі й `BOOT_COMPLETED` не спрацьовують, доки користувач сам не відкриє застосунок; `ApplicationStartInfo.wasForceStopped()` дає змогу це визначити | Behavior changes A15 |
| F12 | В Android 16 задачі JobScheduler/WorkManager, запущені з foreground service, підпадають під квоти часу виконання | Behavior changes A16 |
| F13 | Користувачі Samsung One UI 7 повідомляють про запізнілі push у Thunderbird; у трекері зазначено, що сервіси обмежують кількість IDLE-з'єднань | Thunderbird issues #9239, #11684 |

**Дані з меншою довірою (не офіційні специфікації):**
- Тайм-аути NAT операторів і роутерів — приблизно 5–10 хв, за окремими повідомленнями менше (Fastmail, wirelessmoves, RFC 5383).
- FairEmail радить keep-alive 9 або 15 хв і автоматично переводить акаунт на періодичну перевірку, якщо сервер шле «Still here» частіше ніж раз на 3 хв (FAQ 39, прочитано дослівно).
- Ліміт Gmail — 15 одночасних з'єднань на акаунт (зі зведення FAQ 23 FairEmail, дослівно не читано).

### 2.2. Висновки

1. IMAP IDLE на Android технічно можливий, але лише через постійний foreground service з нотифікацією; без нього лишається періодична перевірка (WorkManager, ≥ 15 хв).
2. Тип сервісу — `specialUse`: дозволений із `BOOT_COMPLETED`, без 6-годинного ліміту.
3. Головний чинник батареї — пробудження радіо; keep-alive усіх IDLE-акаунтів доцільно вирівнювати (інженерне припущення, потребує перевірки на прототипі).
4. Поки сервіс працює, таймери резервної перевірки керуються зсередини сервісу, не через WorkManager (F12). Без сервісу — WorkManager, ≥ 15 хв.
5. Після force-stop застосунок нічого не робить до ручного запуску; після запуску показується стан Stopped (FR-08) і перевіряються пропущені листи.
6. Чесне формулювання для користувача: «зазвичай протягом хвилин; залежить від Android, мережі та сервера». Миттєвість не гарантується.

### 2.3. Ризики

| Ризик | Ймовірність | Вплив | Що перевірити |
|---|---|---|---|
| Прошивки виробників (Samsung, Xiaomi) зупиняють сервіс | Висока | Високий | Прототип на 2–3 прошивках |
| Витрати батареї при IDLE і «шумних» серверах | Середня–висока | Високий | Вимір на прототипі з вирівнюванням keep-alive і без |
| Обмеження `specialUse` у майбутніх версіях Android | Середня | Високий | Стежити за Android 17+ (Thunderbird issue #11387) |
| Користувач не вимикає оптимізацію батареї | Висока | Середній | Чесний UX; рішення — DEC-036 після прототипу |
| Тайм-аути NAT коротші за keep-alive | Середня | Середній | Адаптивний інтервал, тест у мобільній мережі |

### 2.4. Стосується рішень

DEC-006, DEC-007 (затверджено), DEC-008, DEC-036 (див. `docs/12`).

---

## 3. Етап A: технологія та інтерфейс

### 3.1. Основна технологія (DEC-001, затверджено)

| Варіант | Переваги | Недоліки |
|---|---|---|
| **A. Native Kotlin, ядро на чистому Kotlin/JVM (обрано)** | Найпростіше для Beta 1; повний доступ до API Android; найбільше прикладів | Для Windows/Linux знадобиться реорганізація модулів |
| B. KMP + Compose Multiplatform з першого дня | Готовність до Windows/Linux; Compose Desktop стабільний з 1.5 (2023), актуальна 1.12 (серпень 2026) | Складніша збірка; фонова робота, сповіщення й Keystore все одно специфічні для Android |
| C. Flutter / React Native | — | Фонова робота й IDLE потребували б нативного коду |

Подібний підхід у Thunderbird for Android: Compose, Clean Architecture, модулі api/impl, KMP як мета (чи KMP уже в робочому коді — не підтверджено).

### 3.2. Інтерфейс, стан, навігація (DEC-002, DEC-003 частково)

- Jetpack Compose + Material 3; світла й темна теми з перемикачем (DEC-024).
- ViewModel + StateFlow з односторонньою передачею даних (MVI-lite).
- Navigation 3 — стабільна 1.0 з 2025-11-19. Підтримку Navigation 3 у KMP не перевірено.
- Динамічні кольори Material You суперечать стилю макета; за замовчуванням не використовуються.

### 3.3. Мінімальна версія Android (DEC-009, затверджено: minSdk 29)

Дані про розподіл версій — зі сторонніх копій даних Google (жовтень 2026); Google регулярної публічної діаграми більше не публікує, першоджерелом не звірено.

| minSdk | Покриття | Примітка |
|---|---|---|
| 26 | ≈ 99% | Ширша матриця тестування фонової роботи |
| **29 (обрано)** | ≈ 94% | Менше версій для тестування |
| 31 | ≈ 78% | Відсікає кожен п'ятий пристрій |

targetSdk 36: вимога Google Play з 2026-08-31; для GitHub Releases і F-Droid не обов'язкова.

### 3.4. Локалізація (DEC-025, не затверджено)

- Ресурси `values/` (EN) і `values-uk/` (UK); `plurals` для українських форм one/few/many/other.
- Вибір мови: `AppCompatDelegate.setApplicationLocales`; на Android 13+ синхронізується із системними налаштуваннями; `localeConfig` генерується AGP 8.1+. Для Compose-специфічних деталей оновлення інтерфейсу після зміни мови джерел не знайдено.

### 3.5. Доступність

`contentDescription` для TalkBack, підтримка збільшеного шрифту, контраст в обох темах, зони дотику ≥ 48 dp; статус акаунта не передавати лише кольором.

---

## 4. Етап B: бібліотеки IMAP/POP3 (DEC-004, RESEARCH)

Потрібні функції: IMAP (вхід, INBOX, UID, заголовки, IDLE), POP3 (UIDL, `TOP n 0`), TLS із власною перевіркою відбитка сертифіката (DEC-031), можливість OAuth2 у майбутньому.

| Кандидат | IDLE | POP3 UIDL/TOP | Ліцензія | Розвиток | Ризики |
|---|---|---|---|---|---|
| **Eclipse Angus Mail** (Jakarta Mail 2.x) | Так (`IdleManager`, `IMAPFolder.idle`) | Так* | EPL-2.0 OR GPL-2.0 with Classpath Exception | Активний | Офіційних тестів на Android не знайдено; потрібна `angus-activation`; можливі проблеми з R8 і MIME-обробниками; важка |
| `com.sun.mail:android-mail` 1.6.x | Так | Так* | GPL-2.0+CPE / EPL | Застаріла гілка (javax.mail) | Не розглядається |
| Apache Commons Net | Немає готового IDLE (низькорівневий `IMAPClient`) | Так* | Apache-2.0 | Активний (3.13.0, 2026-03) | Розбір заголовків і RFC 2047 — самостійно |
| Код протоколів Thunderbird for Android | Так, перевірений на Android | Так* | Apache-2.0* | Активний | Окремою бібліотекою не публікується*; потрібно копіювати код; ліцензію й модулі не перевірено |
| Власна реалізація | — | — | — | — | Найбільший ризик помилок у протоколі й безпеці |

\* Відомо з попередніх знань; у цьому дослідженні не підтверджено пошуком.

**Висновок:** однозначного кандидата без перевірки на Android немає. За рішенням власника вибір здійснюється за результатами прототипу. Основний кандидат — Angus Mail; запасний — Commons Net (POP3) + власний мінімальний IMAP-шар або запозичений код Thunderbird. Критерії прототипу записано в DEC-004.

**Ліцензія:** EPL-2.0 ймовірно прийнятна для F-Droid, прямого підтвердження не знайдено. Вибір бібліотеки впливає на DEC-026.

---

## 5. Безпека і дані (DEC-005, DEC-018)

### 5.1. Локальна база (DEC-005, затверджено)

Room 3.0 (`androidx.room3`, стабільна 3.0.3, вересень 2026): KSP і корутини обов'язкові, KAPT не підтримується, доступ через драйвери `androidx.sqlite`. Для нового проєкту міграція з Room 2 не потрібна.

### 5.2. Шифрування бази (DEC-018, RESEARCH)

- SQLCipher for Android (`net.zetetic:sqlcipher-android`): остання версія 4.20.0 (2026-10-27), підтримка Room 3 з 4.18.0, minSdk 23.
- **Не підтверджено:** ліцензія Community-версії, сумісність із F-Droid, підтримка 16-КБ сторінок пам'яті.
- Офіційної інтеграції SQLCipher із KMP-Room немає (актуально, якщо проєкт перейде на KMP).
- Альтернатива — шифрувати лише поля; тема й відправник лишаються відкритими, що слабше за вимогу захисту локальної інформації.

### 5.3. Паролі й токени

- `EncryptedSharedPreferences` (`security-crypto`) застаріла, нових версій не буде.
- Офіційна порада — Android Keystore напряму; спільнотна альтернатива — DataStore + Tink.
- Затверджений підхід (DEC-018): ключ AES-256-GCM в Keystore, StrongBox бажаний із запасним варіантом на TEE.
- `setUnlockedDeviceRequired` не використовується: Google радить уникати його для фонового доступу. Сумісно з DEC-017 (ключі не прив'язані до біометрії).

---

## 6. Що не перевірено

- Реальна робота Angus Mail на Android 10–16 після R8.
- Мінімальна версія Android і структура модулів Thunderbird for Android, ліцензія й організація його IMAP/POP3-коду.
- Підтримка Navigation 3 у KMP; зміни Compose Multiplatform 1.13.
- Наявність UIDL/TOP у Commons Net за документацією.
- Ліцензія SQLCipher Community, сумісність із F-Droid, 16-КБ сторінки.
- Витрата батареї, пам'яті й CPU при IDLE; поведінка прошивок виробників; тайм-аути NAT у мобільних мережах.
- Робота Keystore і StrongBox на реальних пристроях.

Усе це потребує прототипу на живих пристроях.

---

## 7. Джерела

- RFC 2177 — https://www.rfc-editor.org/rfc/rfc2177
- RFC 5383 — https://www.rfc-editor.org/rfc/rfc5383.html
- Doze and App Standby — https://developer.android.com/training/monitoring-device-state/doze-standby
- FGS timeouts — https://developer.android.com/develop/background-work/services/fgs/timeout
- FGS types, Android 15 — https://developer.android.com/about/versions/15/changes/foreground-service-types
- Behavior changes, Android 15 — https://developer.android.com/about/versions/15/behavior-changes-all
- Behavior changes, Android 16 — https://developer.android.com/about/versions/16/behavior-changes-all
- Exact alarms, Android 14 — https://developer.android.com/about/versions/14/changes/schedule-exact-alarms
- PeriodicWorkRequest — https://developer.android.com/reference/androidx/work/PeriodicWorkRequest
- Thunderbird for Android — https://github.com/thunderbird/thunderbird-android ; архітектура — https://thunderbird.github.io/thunderbird-android/docs/latest/architecture/index.html ; issues #7736, #9239, #11387, #11415, #11684
- FairEmail FAQ — https://github.com/M66B/FairEmail/blob/master/FAQ.md
- Fastmail про TCP keepalive — https://fastmail.com/blog/tcp-keepalive-ios-5-and-nat-routers
- wirelessmoves про NAT — https://blog.wirelessmoves.com/2020/09/carrier-grade-nat-timeouts-and-how-to-configure-your-xmpp-server.html
- Compose Multiplatform 1.12.0 — https://blog.jetbrains.com/kotlin/2026/08/compose-multiplatform-1-12-0/
- Сумісність Compose Multiplatform — https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html
- Navigation 3 stable — https://android-developers.googleblog.com/2025/11/jetpack-navigation-3-is-stable.html
- Розподіл версій Android — https://composables.com/android-distribution-chart ; https://capgo.app/android-distribution-chart/
- Вимоги до targetSdk — https://developer.android.com/google/play/requirements/target-sdk
- Мова застосунку — https://developer.android.com/guide/topics/resources/app-languages
- Angus Mail FAQ — https://eclipse-ee4j.github.io/angus-mail/FAQ ; ліцензії — https://docs.oracle.com/cd/G13662_01/ogglc/copy-licenses-angus-mail-2.0.3.html
- Apache Commons Net — https://commons.apache.org/proper/commons-net/changes.html
- Room для KMP — https://developer.android.com/kotlin/multiplatform/room
- Міграція Room 2 → 3 — https://developer.android.com/training/data-storage/room/migration-2-to-3
- SQLCipher 4.18.0 — https://www.zetetic.net/blog/2026/08/18/sqlcipher-4.18.0-release/ ; sqlcipher-android — https://github.com/sqlcipher/sqlcipher-android
- Відмова від EncryptedSharedPreferences — https://proandroiddev.com/goodbye-encryptedsharedpreferences-a-2026-migration-guide-4b819b4a537a
- Android Keystore — https://developer.android.com/training/articles/keystore
