# TikTok 48.3.3 mod: Root Guard + Monet accent + JATO crash fix

[![TikTok](https://img.shields.io/badge/TikTok-48.3.3%20(2024803030)-ff0050)](#)
[![LSPosed](https://img.shields.io/badge/framework-LSPosed%20%2F%20Vector-00b894)](#)
[![KernelSU](https://img.shields.io/badge/root-KernelSU-6c5ce7)](#)

*English:* An LSPosed/Vector module and a small KernelSU module for the official TikTok 48.3.3
(`com.zhiliaoapp.musically`, arm64-v8a) on a rooted Pixel 6a running Evolution X / Android 15.
It (1) neutralises the Pipo Probe root/hook-detection signals, (2) **fixes the `libjato.so`
OutOfMemoryError crash** caused by ByteDance JATO patching ART internals on this ROM,
and (3) adds a Material You (Monet) accent recolouring layer and a small companion to the
M3 Expressive-ish look. The official TikTok APK is **not modified or re-signed** — the Xposed
module is injected at runtime.

---

## Что это

Проект для официального **TikTok 48.3.3** (`com.zhiliaoapp.musically`, versionCode `2024803030`,
arm64-v8a) на рутованном **Pixel 6a (Evolution X / Android 15, KernelSU + Zygisk Next +
Zygisk Assistant + Play Integrity Fix + Tricky Store + Vector/LSPosed)**.

Состав:

1. **LSPosed/Vector-модуль `com.tiktokmod.rootguard`** (`module/`, готовый APK — `dist/TikTokRootGuard.apk`):
   - **Root Guard** — подменяет результаты 20 проверок Pipo Probe и crash-SDK (`X.0pDc`, `X.06aH.LJJI`,
     `X.03Xv.LJI`), чтобы TikTok не видел root / Xposed / Frida / разблокированный загрузчик / ADB /
     режим разработчика / эмулятор / клоны приложений / LineageOS-подобный ROM / RW-раздел system.
   - **JATO crash fix** — блокирует инициализацию JATO (`X.02ka.LIZIZ`, `JatoXL.init`, `Jato.init`),
     глушит `GcBlocker`/`DvmGcBlocker`, подменяет **все 225 native-методов** `com.bytedance.common.jato.*`
     заглушками (`JatoNativeStubs`) и дополнительно глушит **120 Java-обёрток** JATO, которые вызывают
     native-код (`JatoJavaStubs`, сгенерированы из 47.9.3 + 48.3.3; на 48.2.1 ставятся 105). Вторая
     часть нужна потому, что на TikTok Next 48.2.1 хуки на сами native-методы не перехватили вызов
     `DeviceInfoUtils.nGetArtApexVersion()` из `X.02xV.LIZ`, и приложение падало с
     `UnsatisfiedLinkError`; обёртки закрывают все такие пути (и `libjato.so` при этом не нужен).
   - **Monet accent** — «как в TikTok You»: брендовые красно-розовые цвета TikTok заменяются на системный
     акцент Material You (`android:color/system_accent1_500`, …) через хуки на цветовые API Android
     (11 хуков без лишних аллокаций). **По умолчанию выключен** (`ENABLE_MONET_THEME = false` в
     `Entry.java`), чтобы не перекрашивать собственные акценты MargyT/тему; включить — поставить `true`
     и пересобрать модуль.
2. **KernelSU-модуль `tt_jato_fix`** (`ksu_jato_fix/`) — политика по версии TikTok (versionCode
   из `/data/system/packages.list`, поле 8):
   - **48.x** (официальный 48.3.3, TikTok Next 48.2.1): bind-mount пустого файла
     `/data/local/tmp/tt_jato_empty` поверх `/data/app/*/com.zhiliaoapp.musically*/lib/*/libjato.so`,
     `libjato.so` не загружается;
   - **47.9.3** (MargyT, TikTok Mod Cloud): bind **не ставится** (если висел — снимается). Блокировка
     библиотеки там приводит к гонке: ранний вызов `DeviceInfoUtils.nGetArtApexVersion()` может
     случиться до инжекта Xposed-модуля и упасть с `UnsatisfiedLinkError`. JATO глушится Java-хуками
     (`JatoJavaStubs` + `hookJatoDirectTasks`).
   `service.sh` раз в 45 секунд перепроверяет версию и докидывает/снимает mount — переживает
   переустановку/обновление без ребута. После смены версии приложения принудительно:
   `su -c 'sh /data/adb/modules/tt_jato_fix/service.sh'` (или перезагрузка).

Оригинальный APK TikTok не патчится и не переподписывается (переподпись меняет `sig_hash`,
ломает Google-вход и палится серверу). Всё работает через runtime-хуки LSPosed/Vector.

## Зачем: найденные проверки и причина краша

Подробный разбор — в [`docs/ANALYSIS.md`](docs/ANALYSIS.md). Кратко:

- Pipo Probe (`X.0Eeo.LIZ`) собирает около 40 полей (`is_root`, `root_packages`, `root_paths`,
  `which_su`, `su_command`, `is_hook`, `hook_framework`, `system_rw`, `is_bootloader`, `is_debugger`,
  `is_developer_mode`, `is_emulator`, `is_multi_app`, `is_qemu`, `is_third_party_roms`,
  `is_cloud_phone`, `is_usb_linking`, …) через статические методы `X.0pDc`, `X.06aH.LJJI()`
  и `X.03Xv.LJI()`.
- **Краш `OutOfMemoryError`** воспроизводился даже с полностью отключённым Xposed-модулем:
  ```
  Fatal signal 6 (SIGABRT) in tid (mdl.log / subtitle-V2 / Looper-V0)
  Abort message: 'No pending exception expected: java.lang.OutOfMemoryError ...'
  Background concurrent mark compact GC freed 82MB ... 0% free, 17179869183GB/17179869183GB
  Throwing OutOfMemoryError "Failed to allocate a 32 byte allocation with 0 free bytes and 0B until OOM,
    target footprint 2762288, growth limit 536870912"
  gcblocker: heap size is too high. cur:-44909456, max:536870912, limit:104857600
  ```
  Причина — `libjato.so` (ByteDance JATO), патчащий ART (`SweepInterpreterCacheOpt`,
  `SetLargeObjectSpaceThresholdByByteSize`, `LosSwapOpt`, `GcBlocker`…). На Evolution X / Android 15
  это ломает учёт кучи ART (`17179869183GB` = `-1`), GC освобождает 0 байт → OOM.
  Лечится только совместно: KernelSU-модуль не даёт `libjato.so` загрузиться, Xposed-модуль
  глушит JATO и заглушает его native-вызовы (`DeviceInfoUtils.nGetArtApexVersion` и др.).

## Требования

- Официальный TikTok **48.3.3** (`com.zhiliaoapp.musically`, arm64-v8a) — версии новее/старее
  не тестировались: имена классов обфусцированы и привязаны к этой сборке.
- **KernelSU** (или совместимый менеджер с поддержкой `/data/adb/modules`) + **Zygisk Next** +
  **Vector/LSPosed** (классический Xposed API 82; проверено на Vector, форк LSPosed).
- Root-доступ (для установки KernelSU-модуля).
- Для сборки: JDK 17+, Android SDK (`platforms;android-35`, `build-tools;35.0.0`), Python 3.

## Установка

1. Установите официальный TikTok 48.3.3 (APK из APKPure/APKMirror), запустите один раз, закройте.
2. Установите APK модуля:
   ```bash
   adb install -r dist/TikTokRootGuard.apk
   ```
   Включите модуль в менеджере LSPosed/Vector и добавьте в scope `com.zhiliaoapp.musically`
   (в Vector: `su -c '/data/adb/lspd/cli modules enable com.tiktokmod.rootguard'` и
   `su -c '/data/adb/lspd/cli scope add com.tiktokmod.rootguard com.zhiliaoapp.musically/0'`).
3. Установите KernelSU-модуль `tt_jato_fix`: скопируйте `ksu_jato_fix/` в
   `/data/adb/modules/tt_jato_fix/` (через `adb push` + `su`) и **перезагрузите телефон**.
   Или соберите zip для KernelSU-менеджера: `module.prop`, `post-fs-data.sh`, `service.sh`
   в корне архива.
   ```bash
   adb push ksu_jato_fix /data/local/tmp/tt_jato_fix
   adb shell su -c 'mkdir -p /data/adb/modules/tt_jato_fix && cp /data/local/tmp/tt_jato_fix/* /data/adb/modules/tt_jato_fix/ && chmod 755 /data/adb/modules/tt_jato_fix/*.sh && chmod 644 /data/adb/modules/tt_jato_fix/module.prop'
   adb reboot
   ```
4. Проверка, что `libjato.so` заблокирован в процессе TikTok:
   ```bash
   adb shell su -c 'grep libjato /proc/mounts | head -1'
   adb shell "su -c 'grep -c libjato /proc/\$(pidof com.zhiliaoapp.musically)/maps'"   # ожидается 0
   ```
   В логах Vector (`su -c 'grep TikTokRootGuard /data/adb/lspd/log/modules_*.log | tail'`) должно быть:
   `JATO native stubs installed: 225`, `JATO initialisation blocked (8 hooks)`,
   `installed 20 hooks`, `installed 11 Monet accent hooks`.

> Важно: пустышка для bind-mount лежит в `/data/local/tmp/tt_jato_empty`, а не в каталоге модуля.
> KernelSU вырезает из mount-namespace приложений монтирования с источником в `/data/adb`
> (`/data/adb/modules/...`), и вариант «пустышка внутри модуля» не работает.

## Сборка Xposed-модуля

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
$env:ANDROID_HOME = 'C:\path\to\android-sdk'   # platforms/android-35 + build-tools/35.0.0
powershell -ExecutionPolicy Bypass -File module\build.ps1
# результат: module\TikTokRootGuard.apk
```
Скрипт делает: `aapt2 compile/link` → `javac` → `d8` → добавление `classes.dex` в APK →
`zipalign` → `apksigner` (ключ `module\keystore.jks` создаётся при первом запуске, в git не входит).
Для сборки используется `module/libs/api-82.jar` (классический Xposed API 82, Apache-2.0).

Перегенерировать заглушки JATO (если обновится TikTok и набор native-методов изменится):
```bash
python tools/list_native.py <распакованный_apk_с_dex> 'Lcom/bytedance/common/jato/' > jato_native_methods.txt
python tools/gen_stubs.py jato_native_methods.txt module/src/com/tiktokmod/rootguard/JatoNativeStubs.java
```
`tools/scan_dex.py` — самодостаточный парсер DEX (строки, классы, методы, `const-string`), который
используют скрипты; им же можно искать проверки рута в любом APK:
```bash
python tools/scan_dex.py apk '(?i)magisk|kernelsu|libjato|which su'
```

## Управление и отладка

```bash
# статус / вкл / выкл Xposed-модуля (Vector CLI)
adb shell su -c '/data/adb/lspd/cli modules ls | grep rootguard'
adb shell su -c '/data/adb/lspd/cli modules disable com.tiktokmod.rootguard'
adb shell su -c '/data/adb/lspd/cli modules enable com.tiktokmod.rootguard'

# логи модуля
adb shell su -c 'grep TikTokRootGuard /data/adb/lspd/log/modules_*.log | tail -30'
adb logcat -s TikTokRootGuard

# перезапуск TikTok
adb shell 'am force-stop com.zhiliaoapp.musically; monkey -p com.zhiliaoapp.musically -c android.intent.category.LAUNCHER 1'

# после обновления TikTok (сменился /data/app/... каталог) без перезагрузки:
adb shell su -c 'sh /data/adb/modules/tt_jato_fix/post-fs-data.sh; am force-stop com.zhiliaoapp.musically'
```

Отключить фикс краша: убрать `/data/adb/modules/tt_jato_fix` и перезагрузиться. Но тогда TikTok
снова начнёт падать с OOM на этом ROM, а с одним Xposed-модулем без KernelSU-части — с
`UnsatisfiedLinkError`.

## Структура репозитория

```
module/                       LSPosed/Vector-модуль (Java, без Gradle)
  src/com/tiktokmod/rootguard/
    Entry.java                root guard + блокировка JATO + GcBlocker no-op
    JatoNativeStubs.java      автогенерированные заглушки 225 native-методов JATO
    ThemeHooks.java           Monet-перекраска (11 хуков)
  res/, assets/xposed_init, AndroidManifest.xml, libs/api-82.jar, add_dex.py, build.ps1
ksu_jato_fix/                 KernelSU-модуль tt_jato_fix (bind-mount пустышки поверх libjato.so)
tools/                        list_native.py, gen_stubs.py, scan_dex.py
dist/TikTokRootGuard.apk      собранный модуль (подпись тестовым ключом разработчика)
docs/ANALYSIS.md              разбор проверок TikTok 48.3.3 и причины OOM-краша
```

## Другие моды (MargyT, TikTokYou)

### MargyT (база TikTok 47.9.3) — проверено, работает

MargyT (versionCode `2024709030`, тот же пакет `com.zhiliaoapp.musically`, переподпись `520f898a`)
на Evolution X падает/висит по двум причинам, обе закрыты модулем:

1. **JATO OOM** — как у стока 48.3.3: `libjato.so` патчит ART. Лечится KernelSU-модулем
   `tt_jato_fix` (пакет тот же, путь `/data/app/...` меняется после установки — `service.sh`
   с фоновым циклом сам перевешивает bind-mount в течение 45 с; вручную:
   `su -c 'sh /data/adb/modules/tt_jato_fix/post-fs-data.sh'`) + 225 JATO-заглушек.
   `X.02ka.LIZIZ`/`X.02kY.LJII`/`Jato.init` в 47.9.3 имеют другие R8-имена (`hook failed …` в логе,
   не мешает), но `JatoXL.init/isInited` и все native-методы `com.bytedance.common.jato.*`
   совпадают — заглушки встают (`JATO native stubs installed: 225`).
2. **LSPlant (`libmargyhook.so`) — главная причина «даже не запускается».** MargyT везёт свой
   ART-хукер на LSPlant: `cat.narezany.margyt.Lsp` (`start/hook/unhook/deoptimize`) + `ArtHooks`.
   На этом ROM LSPlant вешает хуки на `Class::SetStatus`, `ClassLinker::RegisterNative`,
   `FixupStaticTrampolines`, `ScopedSuspendAll` и дедлочит инициализацию классов: главный поток
   и десятки воркеров (включая `margyt-patches`, `npth-worker`, `TeaThread`) застревают в
   `art::mirror::Class::SetStatus` / `ClassLinker::RegisterNative` (стек из `libmargyhook.so`),
   сплэш `cat.narezany.margyt.IconDefault` висит, а NPTH через ~11–14 с абортит процесс с
   `Caused npth-worker failure : SuspendThreadByThreadId timed out: margyt-patches` (tombstone_30/31).
   **Фикс в Xposed-модуле** (`Entry.disableMargytLsplant`, 6 хуков):
   `Lsp.init()I` → `-9` (ArtHooks.install видит ненулевой, не `-1` результат и уходит в свой
   штатный путь «art hooks failed: -9», не запуская libmargyhook), `Lsp.start()` → `-9`,
   `Lsp.hook(Member,Object,Method)` → `null`, `Lsp.hook(Member,Callback)` → `false`,
   `unhook`/`deoptimize` → `false`. В логе: `MargyT LSPlant disabled (6 hooks)` и
   `MargyT Lsp.init (LSPlant blocked) -> -9`.
   Побочный эффект: встроенные цветовые ART-хуки MargyT (`ArtHooks`) не ставятся. Наш Monet-слой
   в текущей сборке выключен (`ENABLE_MONET_THEME = false`), так что цвета MargyT/его акцент не
   перекрашиваются — интерфейс выглядит как задумано в MargyT.

Проверка на устройстве: после фикса MargyT проходит сплэш и открывает экран входа
(`SignUpOrLoginActivity` → `SparkActivity`, «Verify identity»), pid живёт, crash-буфер пуст.
NPTH-репорты от прошлых падений (`/data/data/com.zhiliaoapp.musically/files/npth/crash/*`)
можно удалить — они больше не нужны (но и не мешают после отключения LSPlant).

Root Guard-хуки в MargyT частично не находят методы (`self-test failed: X.0pDc#LJFF`) — это
логируется и не мешает: мод и так без root, anti-tamper в нём снят.

### TikTok Mod Cloud (база 47.9.3) — проверено, работает

TikTok Mod Cloud (Дмитрий Нечипоренко, 1.0.6 Beta на базе TikTok 47.9.3; `com.zhiliaoapp.musically`
versionCode `2024709030`, переподпись `4e37be80`, 53 dex).

- Первый запуск с прежней политикой (`libjato.so` заблокирован bind-mount'ом) упал через ~0.7 с:
  `FATAL EXCEPTION: tp-io-1 java.lang.UnsatisfiedLinkError: ... DeviceInfoUtils.nGetArtApexVersion()`
  ← `DeviceInfoUtils.LIZ` ← `X.02n2.LIZ` ← `X.07Yp.run`. Причина — **гонка**: в verbose-логе Vector
  для этого pid нет даже «Loading Vector/Xposed», т.е. Xposed-модуль не успел заинжектиться и
  поставить заглушки до раннего вызова JATO в рабочем потоке, а `libjato.so` уже был заблокирован.
- Исправление:
  1. `JatoJavaStubs` перегенерированы с учётом dex Mod Cloud (`gen_jato_wrappers.py` по
     распакованному APK: 110 обёрток; на устройстве `JATO java wrapper stubs installed: 109`).
  2. Добавлен `hookJatoDirectTasks`: no-op для `JatoBootFinishTask.run`, `JatoInitTask.run`,
     `ArtSystemOptTask.run` (в них JATO-native вызывается напрямую, минуя обёртки) + обфусцированные
     прямые вызыватели `X.04DQ.run`, `X.04Dd.LIZ`, `X.0VGW.run` (`JATO direct task hooks: 5`, в логе
     живой вызов `JatoInitTask.run → null`).
  3. `tt_jato_fix` теперь блокирует `libjato.so` только для versionCode `20248*`; для 47.9.3-баз
     bind снят (`mounts` остались только на старых `deleted`-путях от прошлых установок, они
     безвредны). `libjato.so` загружается, ранний вызов `DeviceInfoUtils` проходит штатно, а
     JATO-оптимизации не запускаются из-за Java-хуков.
- Результат: Mod Cloud проходит сплэш `SplashActivity` → `SignUpOrLoginActivity` (далее `X.2w7R`),
  pid 10168 жив 2+ минуты, `Fatal signal`/`UnsatisfiedLinkError`/`SuspendThread` нет.
  Логи: `modcloud1.txt` (до), `modcloud2.txt` (после); скриншот `modcloud_screen1.png`.

### TikTok Next (база 48.2.1) — проверено, работает

TikTok Next (`com.zhiliaoapp.musically` 48.2.1, versionCode `2024802022`, переподпись `e6a0f8d3`):

- `tt_jato_fix` подхватывает новый каталог `/data/app/...` тем же glob'ом (`post-fs-data.sh` /
  цикл `service.sh`) — `libjato.so` заблокирован;
- Xposed-модуль инжектится по тому же scope. Root Guard-хуки в 48.2.1 не находят методов
  (`installed 0 hooks` — другие R8-имена), это не мешает; `JATO initialisation blocked (4 hooks)`,
  `MargyT LSPlant disabled (6 hooks)` (класс `cat.narezany.margyt.Lsp` в Next тоже есть, хотя
  `libmargyhook.so` в libs нет), `JATO native stubs installed: 225`,
  `JATO java wrapper stubs installed: 105`.
- Без `JatoJavaStubs` Next падал сразу после старта:
  `FATAL EXCEPTION: tp-io-1 java.lang.UnsatisfiedLinkError: No implementation found for int
  com.bytedance.common.jato.util.DeviceInfoUtils.nGetArtApexVersion()` ← `DeviceInfoUtils.LIZ` ←
  `X.02xV.LIZ` ← `X.0Dtc.run`. Хуки на native-методы (225 шт.) этот вызов не перехватили
  (native-методы JATO в Vector, по-видимому, не хукаются), а обёртка `DeviceInfoUtils.LIZ` —
  обычный Java-метод. Поэтому в модуль добавлен `JatoJavaStubs` — заглушки на все Java-обёртки
  JATO, вызывающие native (`tools/gen_jato_wrappers.py` + `tools/gen_jato_java_stubs.py`,
  объединённый список из 47.9.3 и 48.3.3, 120 методов).
- Результат: Next проходит сплэш `SplashActivityIconClassic` и показывает онбординг
  («When's your birthday?»), pid жив, `UnsatisfiedLinkError`/`Fatal signal` нет.

### TikTokYou (база 47.9.3)

KernelSU-часть, 225 JATO-заглушек и `MargyT Lsp*`-хук (классы `cat.narezany.margyt.Lsp` в
TikTokYou нет — хуки просто не установятся) должны подойти. Если TikTokYou тоже использует
LSPlant/свой ART-хукер — найти его нативный мост по аналогии (`tools/list_native.py` по dex,
поиск `Lsp`/`lib*objection*/libmargyhook` в `lib/arm64-v8a`) и заглушить его `init`/`start` в
`Entry.java`. Monet-слой лучше выключить (`ENABLE_MONET_THEME = false`), чтобы не конфликтовать
с собственным акцентом TikTokYou (`Z.zh`).

## Ограничения и предупреждения

- **Целевая версия — TikTok 48.3.3** (arm64-v8a); протестировано также на MargyT 47.9.3 (см. выше).
  Obfuscated-имена (`X.0pDc`, `X.0Eeo`, `X.06aH`, `X.03Xv`, `X.02ka`, `X.02kY`) привязаны к версии;
  после обновления TikTok их нужно перепроверять, часть root-хуков на 47.9.3 уже не совпадает.
- **Против native-проверок `libmetasec_ov.so`** (`env_root`, `env_hook`) Java-хуки не помогают —
  для них нужны Zygisk Assistant / DenyList / Umount (у автора стоят).
- **Monet-слой** перекрашивает только брендовые цвета, передаваемые через Android color API.
  Формы, типографика и анимации Material 3 Expressive и элементы, рисуемые Compose/картинками,
  не меняются. Акцент берётся из текущей темы «Обои и стиль» (у автора была монохромная тема →
  `#ff777777`).
- **Модифицированный клиент = риск для аккаунта.** TikTok может заметить подмену ответов probe;
  используйте тестовый аккаунт. Авторы не несут ответственности за блокировки.
- Модуль не обходит Google Play Integrity / hardware attestation и не предназначен для обхода
  платной подписки, DRM или доступа к чужим данным.
- JATO-заглушки сгенерированы по DEX TikTok 48.3.3; при обновлении TikTok набор native-методов может
  измениться (перегенерируйте, см. выше). Без KernelSU-части заглушки безвредны, но бесполезны —
  краш OOM вернётся.

## Благодарности / источники

- [akitaonrails/tiktok_analysis](https://github.com/akitaonrails/tiktok_analysis) — статический анализ TikTok v46–47,
  описание Pipo Probe, metasec и анти-тампера.
- [icysymmetra/tiktok-patches-for-morphe](https://github.com/icysymmetra/tiktok-patches-for-morphe) — Morphe-патчи Metra
  TikTok Patches (сигнатуры пяти root-методов и схемы ответов для 48.1.3).
- [fossSquad/tiktokyou](https://github.com/fossSquad/tiktokyou) — идея Monet-перекраски через хуки цветовых API.
- Xposed API 82 — `module/libs/api-82.jar`.

## Лицензия

MIT — см. [LICENSE](LICENSE). Проект не содержит кода или бинарников TikTok; APK TikTok в репозиторий
не входит и не распространяется.
