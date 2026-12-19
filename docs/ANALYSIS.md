# Разбор TikTok 48.3.3 (arm64-v8a): проверки окружения и причина OOM-краша

Цель разбора: официальный APK **TikTok 48.3.3** (`com.zhiliaoapp.musically`, versionCode `2024803030`,
SHA-256 подписи `9041803e…2ab5ba`, `CN=musical.ly`), 57 dex, 293 arm64 `.so`.
Инструменты: `dexdump` (build-tools 35) + Python-парсер DEX (`tools/scan_dex.py`), `jadx` для
точечных классов, `aapt2`, `apksigner`, логи `logcat`/tombstone с устройства
(Pixel 6a, Evolution X 10.7 / Android 15, KernelSU + Zygisk Next + Zygisk Assistant + PIF +
Tricky Store + Vector/LSPosed).

> Номера методов/классов обфусцированы R8 и действительны только для этой сборки.

## 1. Pipo Probe — `X.0Eeo.LIZ` (classes8.dex)

Статический резолвер полей: по строковому имени поля вызывает проверку из каталога `X.0pDc`
(classes25.dex), `X.06aH` (classes4.dex) и т.п. и заворачивает результат в `JSONObject`/`JSONArray`.

| Метод `X.0pDc` | Поле probe / JSON-ключ | Что проверяет |
|---|---|---|
| `LJ(Context)` | `root_packages` | установленные пакеты рут-менеджеров (`topjohnwu.magisk`, `kernelsu`, `apatch`, `supersu`, `kingroot`, `rootcheck`…) |
| `LJFF()` | `root_paths` | файлы `su`/`magisk`/`busybox` по ~40 путям (`/system/bin/su`, `/system/xbin/su`, `/sbin/su`, `/su/bin/su`, `/data/adb/magisk`, `/data/adb/riru`, `/data/adb/lspd`, `/data/local/tmp/frida-server`…) |
| `LJI()` | `su_command` | `su -c id`, проверка `uid=0` → `{"state":"detected/not_detected/unknown","uidZero":"true/false"}` |
| `LJIILIIL()` | `which_su` | `sh -c "which su"` → `{"state":…,"path":…}` |
| `LIZJ(Context)` | `hook_framework` | классы/файлы Xposed, LSPosed, EdXposed, Frida, Substrate, Cydia, `lspd`, `riru`, `/system/framework/XposedBridge.jar`, `libxposed_art.so`, `libsubstrate.so`, `frida-server`, скан `/proc/self/maps` и т.д. → `{"summary":{"hit","unknown","hook"},"items":[...]}` |
| `LJIJJLI(Context)` | `is_hook` | `summary.hook` из `LIZJ` |
| `LJIIIZ()` | `system_rw` | парсинг `/proc/mounts`: смонтирован ли `/system` на запись (summary `systemRw`, `systemDir`, `items`) |
| `LJIILLIIL()` | `is_bootloader` | `ro.boot.flash.locked == "0"` или `ro.boot.verifiedbootstate` содержит `orange` |
| `LJIJ(Context)` | `is_debugger` | `Settings.Global.adb_enabled > 0` или `FLAG_DEBUGGABLE` |
| `LJIJI(Context)` | `is_developer_mode` | `development_settings_enabled != 0` |
| `LJIJJ()` | `is_emulator` | `Build.FINGERPRINT/MODEL/MANUFACTURER/BRAND/DEVICE/PRODUCT` (`generic`, `google_sdk`, `Emulator`, `Android SDK built for x86`, `Genymotion`) |
| `LJJI(Context)` | `is_multi_app` | клоны/мультиапп: `com.tencent.multiopen`, `lbe.parallel`, `island`, `dual`, `parallel`, `clone`… |
| `LJIIJ()` / `LJJIII()` | `third_party_rom_jar` / `is_third_party_roms` | `org.lineageos.platform.jar`, `org.cyanogenmod.*`, `org.mokee.*` (LineageOS на Pixel 6a детектился бы) |
| `LIZLLL()` / `LJJII()` | `qemu_paths` / `is_qemu` | `/dev/qemu_pipe`, `/dev/qemu_trace`, `ro.kernel.qemu=1` |
| `LIZIZ()` / `LJIIZILJ()` | `cloud_phone_path` / `is_cloud_phone` | облачные телефоны (Redfinger, `haima`, `longene`, docker/anbox артефакты) |
| `LJJIIJZLJL(Context)` | `is_usb_linking` | sticky broadcast `android.hardware.usb.action.USB_STATE`, `connected` |
| `LJJIIZ()` / `LJJIIZI()` | `is_proxy` / `is_vpn` | системный HTTP-прокси; интерфейсы `tun0`/`tun1`/`ppp` |
| `LJJIIJ(Context)` | — | USB-устройства с video-интерфейсом (USB-камера) |
| `LJIILL(Context)`, `LJIL(Context)`, `LJJ(Context)` | — | accessibility services, активный звонок, микрофон |

Схемы «чистых» ответов взяты из собственных пустых веток этих методов:

```
LJFF()            -> {"summary":{"hit":0,"unknown":0,"rootPath":false},"items":[]}
LJ(Context)       -> {"summary":{"hit":0,"unknown":0,"rootPackage":false},"items":[]}
LJI()             -> {"state":"not_detected","uidZero":"false"}
LJIILIIL()        -> {"state":"not_detected","path":""}
LIZJ(Context)     -> {"summary":{"hit":0,"unknown":0,"hook":false},"items":[]}
LJIIIZ()          -> {"summary":{"hit":0,"unknown":0,"systemRw":false},"systemDir":{...},"items":[]}
LIZLLL()          -> {"summary":{"hit":0,"unknown":0,"qemu":false},"roKernelQemu":"","items":[]}
LIZIZ()           -> {"summary":{"hit":0,"unknown":0,"cloudPhone":false},"items":[]}
LJIIJ()           -> {"summary":{"hit":0,"unknown":0,"nonAosp":false},"items":[]}
```

## 2. `X.06aH.LJJI()Z` (classes4.dex)

Возвращает `true`, если `Build.TAGS` содержит `test-keys`, существует `/system/app/Superuser.apk`,
или `which su` / `busybox which su` / `/system/xbin/which su` что-то находит. Используется probe
как поле `is_root`.

## 3. `X.03Xv.LJI()Z` (classes2.dex)

Проверка путей `su` для crash-SDK: `/data/local/su`, `/data/local/bin/su`, `/data/local/xbin/su`,
`/system/xbin/su`, `/system/bin/su`, `/system/bin/.ext/su`, `/system/bin/failsafe/su`,
`/system/sd/xbin/su`, `/system/usr/we-need-root/su`, `/sbin/su`, `/su/bin/su`.

## 4. Native: `libmetasec_ov.so`

Строки `env_root`, `env_hook` в таблице полей `device_status … env_root … env_hook … booleanValue …
wifi_status … micphone_status`. Java-методов с такими именами в DEX нет — проверка и передача флага
целиком нативная. Java-хуки её не меняют; нужны KernelSU DenyList/Umount + Zygisk Assistant
(или нативный хук).

## 5. Причина OOM-краша: `libjato.so` (ByteDance JATO)

Краш воспроизводился **с полностью отключённым Xposed-модулем** (`vector-cli modules disable`,
в verbose-логе Vector для процесса нет ни одного загруженного модуля), т.е. это не следствие
root-хуков и не обычная утечка памяти.

Симптомы в `logcat`/tombstone:

```
Fatal signal 6 (SIGABRT), code -1 (SI_QUEUE) in tid (mdl.log / subtitle-V2 / VDecod2-V1 / Looper-V0)
Abort message: 'No pending exception expected: java.lang.OutOfMemoryError: OutOfMemoryError thrown
  while trying to throw an exception; no stack trace available'
#09 art::gc::Heap::AllocObjectWithAllocator<... NewStringUTFVisitor ...>  (часто из libttmplayer.so)
#10 art::JNI<false>::NewStringUTF
...
Background concurrent mark compact GC freed 82MB AllocSpace bytes, 268(67MB) LOS objects,
  0% free, 17179869183GB/17179869183GB
Throwing OutOfMemoryError "Failed to allocate a 32 byte allocation with 0 free bytes and 0B until OOM,
  target footprint 2762288, growth limit 536870912" (VmSize 50133144 kB)
gcblocker: heap size is too high. cur:-44909456, max:536870912, limit:104857600
```

- `17179869183GB` = `(2^64-1)` в пересчёте из байт — то есть размер/лимит кучи ART стали `-1`.
  До этого момента GC нормально писал `44–60% free, 59MB/107MB`, затем в одну секунду — `0% free`.
- `target footprint 2762288` (2.7 МБ занято) при `growth limit 536870912` (512 МБ, `largeHeap=true`):
  OOM происходит не из-за нехватки памяти, а из-за сломанного учёта кучи.
- За несколько секунд до этого в логах — инициализация JATO:
  ```
  D/nativeloader: Load .../lib/arm64/libjato.so using class loader ns clns-9
  E/shadowhook_tag: shadowhook version 2.0.1-rc.15: shadowhook init(default_mode: SHARED ...)
  W/SweepInterpreterCacheOpt: SweepInterpreterCacheOpt >= U / init success
  W/soft_ref_lru: SoftReferenceLru enable success 20, 24, 8
  E/jato: large object remove init 1, 1, 0
  W/art_sym: art runtime: ..., class_linker index: 150, java_vm_ext index: 158
  E/art_sym: art ThreadListInstance index: 146
  W/art_sym: art heap index: 128
  W/offset_utils: large_object_threshold_index :84
  W/jato: SetLargeObjectSpaceThresholdByByteSize 4096 success
  ```
  `libjato.so` — проприетарный «ускоритель» ByteDance (`com.bytedance.common.jato.*`,
  225 native-методов), который через ShadowHook и поиск символов в `libart.so` патчит приватные
  структуры ART: GC blocker (`GcBlocker`/`DvmGcBlocker`), порог Large Object Space, кэш
  интерпретатора, TLAB, параметры GC (`HeapGcParamsOpt`), `LosSwapOpt`, `SoftReferenceLruOpt` и др.
  На Evolution X / Android 15 его хардкод несовместим с ART.

Попытки решения и почему итог такой:

1. Xposed-хуки на `GcBlocker` (9) и `DvmGcBlocker` (3) → no-op: краш отложился с 30–90 с до ~6 мин,
   `gcblocker: heap size is too high` продолжал появляться.
2. Хуки на `JatoXL.init`, `JatoXL.initInternal`, `Jato.init`, `JatoXL.isInited`, `X.02ka.LIZIZ` → `false`:
   не помогло — `libjato.so` загружается и инициализируется нативно раньше/параллельно установке хуков
   (в логах видно продолжение `SweepInterpreterCacheOpt init success`, `SetLargeObjectSpaceThreshold…`).
3. **KernelSU-модуль `tt_jato_fix`**: bind-mount пустого файла поверх `libjato.so` в `/data/app/...`.
   - Источник bind-mount должен быть вне `/data/adb` (используется `/data/local/tmp/tt_jato_empty`):
     KernelSU в изолированном mount-namespace приложений вырезает монтирования с источником из
     `/data/adb/modules`.
   - После перезагрузки `post-fs-data.sh` применяет монтирование до старта zygote; проверка:
     `check2.sh` → `app ns=... libjato_mount=1 jato_maps=0`.
4. С заблокированным `libjato.so` TikTok стал падать с
   `java.lang.UnsatisfiedLinkError: No implementation found for int com.bytedance.common.jato.util.DeviceInfoUtils.nGetArtApexVersion()`
   (стек: `X.03EL.LJIIJ → JitBlock.LIZIZ → DeviceInfoUtils.LIZ → DeviceInfoUtils.nGetArtApexVersion`).
   Решение: `JatoNativeStubs.java`, сгенерированный `tools/gen_stubs.py` из `tools/list_native.py` —
   225 хуков на все native-методы `com.bytedance.common.jato.*`, возвращающие `false`/`0`/`null`.
   Плюс 8 хуков инициализации JATO в `Entry.java`.

После этого (проверено на устройстве):
- `JATO native stubs installed: 225`, `JATO initialisation blocked (8 hooks)`;
- `jato_maps=0`, в логах нет `libjato`/`SweepInterpreterCacheOpt`/`SetLargeObjectSpaceThreshold`;
- нет `UnsatisfiedLinkError`, нет новых tombstone;
- процесс TikTok живёт 5+ минут, Java Heap ходит 2 → 228 → 120 МБ и собирается GC, PSS 0.4–1.1 ГБ
  при проигрывании видео.

## 6. Monet-перекраска (по мотивам TikTok You)

В `fossSquad/tiktokyou` (декомпилированный мод TikTok 47.9.3) тема сделана в `Z.zh` (`ThemeHelper`):
хуки на `Color.parseColor`, `Paint.setColor`, `TextView.setTextColor`, `GradientDrawable.setColor/setStroke`,
`View.setBackgroundColor`, `Drawable.setTint(Int)`, `ImageView.setColorFilter`, `ColorStateList.valueOf`,
`TypedArray/Resources/Context.getColor…` заменяют брендовые цвета TikTok (30 ARGB-констант + эвристика
`R >= 160 && R - max(G,B) >= 48`) на акцент Material You (`android:color/system_accent1_500/600`,
`system_accent2_500`, `system_accent3_500`). Собственные экраны настроек TikTok You рисует кодом
(`GradientDrawable`, кастомные шрифты) — к Material 3 Expressive это относится только в них, не во всём TikTok.

В этом модуле портирована только перекраска (11 хуков, без пересоздания `ColorStateList`):
`Paint.setColor`, `View.setBackgroundColor`, `TextView.setTextColor`, `GradientDrawable.setColor/setStroke`,
`Drawable.setTint`, `ImageView.setColorFilter`, `DrawableCompat.setTint` (аргументы) и
`Color.parseColor`, `Resources.getColor`, `Context.getColor`, `TypedArray.getColor`,
`ContextCompat.getColor`, `ResourcesCompat.getColor` (результат). Акцент кешируется из ресурсов
`android:color/system_accent*` первого доступного `Context`.

## 7. MargyT (TikTok 47.9.3) — LSPlant `libmargyhook.so`

MargyT (`com.zhiliaoapp.musically` 47.9.3, versionCode 2024709030, переподпись `520f898a`)
после блокировки `libjato.so` всё равно не запускался: сплэш `cat.narezany.margyt.IconDefault`
висит, через 11–14 с процесс абортится:

```
Fatal signal 6 (SIGABRT) code -6 (SI_TKILL) in tid (margyt-patches / tp-io-21)
Abort message: 'Caused npth-worker failure : SuspendThreadByThreadId timed out:
  margyt-patches: state&flags: 0xb, ... appr. total wait time: 4.008s'
```

`debuggerd -b <pid>` (пока процесс висел на сплэше) показал картину:

- главный поток и `tp-io-4` — `art::ClassLinker::RegisterNative+4` ← `libmargyhook.so+0x3d370`
  ← `artFindNativeMethodRunnable` (JNI-резолв native-метода);
- 19 потоков (`margyt-patches`, `npth-worker`, `TeaThread`, …) — `art::mirror::Class::SetStatus+4`
  ← `ClassLinker::InitializeClass` ← `EnsureInitialized` (в т.ч. из `NetworkSecurityTrustManager`
  при TLS handshake OkHttp);
- в `libmargyhook.so` (517 КБ) — LSPlant: `Lsp_start/Lsp_hook/Lsp_unhook/Lsp_deoptimize`,
  строки `LSPlant Hook`, `shadowhook_hook_func_addr_2`, символы хуков
  `art::mirror::Class::SetStatus`, `art::ClassLinker::RegisterNative`,
  `ClassLinker::FixupStaticTrampolines`, `ScopedSuspendAll`, `art::Dbg::SuspendVM`.

Java-обвязка: `cat.narezany.margyt.Lsp` (native `start()I`, `hook(Member,Object,Method)Method`,
`hook(Member,Callback)Z`, `unhook(Member)Z`, `deoptimize(Member)Z`) и `ArtHooks.install(Context)`:
`r = Lsp.init(); if (Lsp.later(r)) { retry later } ; installed = true; if (r == 0) { …ставить хуки… }
else { state = "failed: " + r; Diary.note("art hooks failed: " + r); return; }`.
`Lsp.init()` грузит `margyhook` (`System.loadLibrary`) и вызывает native `start()`.

LSPlant на ART Evolution X вешает ART в `Class::SetStatus`/`RegisterNative`; `npth-worker`
(аплоадер crash-логов ByteDance NPTH) и `margyt-patches` (MargyT `cat.narezany.margyt.Patches.run`
→ `GET https://margy.narez.xyz/api/patches?mod=2.5.2` через OkHttp HTTPS) одновременно лезут в
инициализацию класса сетевой безопасности, ART пытается приостановить владельца
(`Monitor::InflateThinLocked → ThreadList::SuspendThreadByThreadId`), не может за 4 с и абортит
(`Thread::AbortInThis`). Пока в `files/npth/crash/*` лежат репорты прошлых крашей, `npth-worker`
при каждом старте снова грузит их по HTTPS — отсюда цикл падений.

Фикс в Xposed-модуле (`Entry.disableMargytLsplant`, 6 хуков):
`Lsp.init()I → -9` (не 0 и не -1 → `ArtHooks.install` уходит в штатный «art hooks failed: -9», не
вызывая `Lsp.start`), `Lsp.start()I → -9`, `Lsp.hook(Member,Object,Method) → null`,
`Lsp.hook(Member,Callback) → false`, `Lsp.unhook/deoptimize → false`. `libmargyhook.so`
остаётся на диске (никаких `UnsatisfiedLinkError`), но LSPlant не стартует. После фикса MargyT
проходит сплэш и открывает экран входа (`SignUpOrLoginActivity` → `SparkActivity`, «Verify identity»).

## 8. TikTok Next 48.2.1 — native-методы JATO и Java-обёртки

TikTok Next (versionCode 2024802022, переподпись `e6a0f8d3`) — та же схема, что у стока/MargyT:
`libjato.so` + 225 native-методов `com.bytedance.common.jato.*`, плюс класс
`cat.narezany.margyt.Lsp` (LSPlant-обвязка MargyT-патчей; `libmargyhook.so` в libs нет).

1. `tt_jato_fix` после `post-fs-data.sh` блокирует `libjato.so` по новому пути
   `/data/app/~~37PBojgGTQJ4f7ZBNzVAkQ==/com.zhiliaoapp.musically-ADsjc7FCWecoLyEUK1oAjg==/lib/arm64/libjato.so`.
2. Xposed-модуль: root-хуки 48.3.3 в 48.2.1 не находят методов (`installed 0 hooks`), JATO-инициализация
   блокируется частично (4 хука: `JatoXL.init/initInternal/isInited`, `Jato.isInited`; `X.02ka.LIZIZ`,
   `X.02kY.LJII`, `Jato.init` в 48.2.1 отсутствуют под этими именами), LSPlant-хуки (6) встают,
   `JATO native stubs installed: 225`.
3. Краш Next: `FATAL EXCEPTION: tp-io-1 java.lang.UnsatisfiedLinkError: No implementation found for int
   com.bytedance.common.jato.util.DeviceInfoUtils.nGetArtApexVersion()`, стек:
   `DeviceInfoUtils.nGetArtApexVersion(Native Method) ← DeviceInfoUtils.LIZ ← X.02xV.LIZ ← X.0Dtc.run ←
   ThreadPoolExecutor.runWorker`. Т.е. 225 хуков на native-методы вызов не перехватили (в Vector
   legacy-хук на native-метод, видимо, не меняет резолв `artFindNativeMethodRunnable`), а путь
   `X.0Dtc.run → X.02xV.LIZ` не проверяет `JatoXL.isInited()`.
4. Решение — `JatoJavaStubs.java`: заглушки на **Java-обёртки** JATO, которые вызывают native-методы.
   Список: `tools/gen_jato_wrappers.py` сканирует dex `apk/` (48.3.3) и `margyt_apk/` (47.9.3), находит
   113 + 109 методов (объединение 120) — `DeviceInfoUtils.LIZ/LJFF`, `HeapGcParamsOpt.LIZ`,
   `SoftReferenceLruOpt.LIZ/LIZIZ`, `JitBlock.*`, `TlabOpt.LIZ`, `DexTricksNativeHolder.*` и т.д.;
   `tools/gen_jato_java_stubs.py` генерирует `install(ClassLoader)` с возвратом `false`/`0`/`""`/`null`
   по типу возврата. В Next установилось 105 из 120 (остальные — методы, существующие только в одной из
   версий), лог: `JATO java wrapper stubs installed: 105`.
5. Итог: Next запускается — проходит `SplashActivityIconClassic` и показывает онбординг
   «When's your birthday?»; `UnsatisfiedLinkError`/`Fatal signal` нет, pid жив.

## 9. TikTok Mod Cloud 47.9.3 — гонка инжекта и политика tt_jato_fix

TikTok Mod Cloud (1.0.6 Beta, база 47.9.3; versionCode `2024709030`, переподпись `4e37be80`, 53 dex;
сигнатура `4e37be80`, путь `/data/app/~~YQPM_oYWH_VCkbpJpQTIAA==/com.zhiliaoapp.musically-7dzN9_jr4YwzRSelmEU6gA==`).

1. С прежней политикой (`libjato.so` перекрыт пустышкой для всех версий) процесс 6100 упал через
   0.68 с после старта: `FATAL EXCEPTION: tp-io-1 UnsatisfiedLinkError: DeviceInfoUtils.nGetArtApexVersion()
   ← DeviceInfoUtils.LIZ ← X.02n2.LIZ ← X.07Yp.run`. В `verbose_*.log` Vector для pid 6100 есть только
   `VectorZygiskBridge GET_BINDER` и сам FATAL — **ни «Loading Vector/Xposed», ни строк TikTokRootGuard**:
   Xposed-модуль не успел заинжектиться, а `libjato.so` уже был заблокирован → ранний вызов JATO-native
   из рабочего потока `tp-io-1` бросил ULE.
2. DEX Mod Cloud разобран (`modcloud-base.apk`, `modcloud_apk/`, 53 dex):
   - JATO native-методы те же 225; Java-обёртки: `gen_jato_wrappers.py modcloud_apk` → 110 методов
     (все 109 из списка 47.9.3 + 48.3.3, кроме одного, установились на устройстве:
     `JATO java wrapper stubs installed: 109`);
   - прямые вызыватели JATO-native вне пакета `com.bytedance.common.jato` (5 шт.,
     `find_outside_native_callers.py`): `JatoBootFinishTask.run → SweepInterpreterCacheOpt.enable`,
     `ProfileEditFragment.initView → HeapGcParamsOpt.nativeAdjustHeapGcParameters`,
     `LX/04DQ.run → JitOptions.compilerOptionsSupport14`, `LX/04Dd.LIZ → SchedulerNativeHolder.nativeInit`,
     `LX/1424.create → LogCut.initLogCutInternal`.
3. Решение:
   - `hookJatoDirectTasks` в `Entry.java`: no-op для `JatoBootFinishTask.run`, `JatoInitTask.run`,
     `ArtSystemOptTask.run` (+ `X.04DQ.run`, `X.04Dd.LIZ`, `X.0VGW.run` если найдутся) — 5 хуков;
   - `tt_jato_fix` (`post-fs-data.sh`/`service.sh`): функция `jato_allowed()` читает versionCode из
     `/data/system/packages.list` (8-е поле) и ставит bind **только для `20248*`** (48.3.3 / Next
     48.2.1). Для 47.9.3 (`2024709030`: MargyT, Mod Cloud) bind не ставится и снимается, если висел.
     Старые mount'ы на `…==deleted==/lib/arm64/libjato.so` от прошлых установок остаются в
     `/proc/mounts`, но относятся к удалённым каталогам и ни на что не влияют.
4. Проверка Mod Cloud: `JATO java wrapper stubs installed: 109`, `JATO direct task hooks: 5`,
   `JatoInitTask.run → null`, `JatoXL.isInited → false`; процесс 10168 жив, проходит
   `SplashActivity → SignUpOrLoginActivity → X.2w7R`, crash-буфер пуст. В текущем каталоге
   Mod Cloud `libjato.so` не перекрыт (`grep libjato /proc/mounts` показывает только deleted-пути).

## 10. Что осталось за рамками

- `libmetasec_ov.so` (`env_root`/`env_hook`) — только нативный обход (DenyList/Umount/Zygisk Assistant).
- Pipo Probe запускается по серверным входам (KYC/платежи и т.п.); self-test модуля проверяет
  возвраты хуков, а живые вызовы `is_emulator`/`is_developer_mode`/`is_bootloader`/`is_debugger`/
  `is_multi_app`/`is_usb_linking` видны в логах при обычном запуске.
- Обновления TikTok: имена `X.0pDc`, `X.0Eeo`, `X.06aH`, `X.03Xv`, `X.02ka`, `X.02kY` и набор
  native-методов JATO нужно перепроверять.
