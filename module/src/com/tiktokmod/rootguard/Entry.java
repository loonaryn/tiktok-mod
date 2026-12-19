package com.tiktokmod.rootguard;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * TikTok Root Guard - LSPosed / Vector module for TikTok 48.3.3 (com.zhiliaoapp.musically).
 *
 * The Pipo Probe collector (X.0Eeo.LIZ) resolves its environment fields through the
 * catalog class X.0pDc, plus X.06aH.LJJI for "is_root" and X.03Xv.LJI for the crash SDK.
 * This module replaces the results of the root / hook / bootloader / ADB / developer-mode /
 * emulator / clone-app / system-rw probes with clean values, keeping the exact JSON schemas
 * the app expects.
 */
public class Entry implements IXposedHookLoadPackage {

    private static final String TAG = "TikTokRootGuard";

    private static final Set<String> TARGETS = new HashSet<String>(Arrays.asList(
            "com.zhiliaoapp.musically",
            "com.zhiliaoapp.musically.go",
            "com.ss.android.ugc.trill",
            "com.ss.android.ugc.aweme"));

    private static final Set<String> LOGGED = new HashSet<String>();

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!TARGETS.contains(lpparam.packageName)) {
            return;
        }
        log("loaded into " + lpparam.packageName + " pid=" + android.os.Process.myPid());
        int hooks = 0;
        try {
            hooks += hookCatalog(lpparam.classLoader);
        } catch (Throwable t) {
            log("hookCatalog failed: " + t);
        }
        hooks += hookConstant(lpparam.classLoader, "X.06aH", "LJJI",
                new Class<?>[0], Boolean.FALSE, "X.06aH.LJJI (is_root)");
        hooks += hookConstant(lpparam.classLoader, "X.03Xv", "LJI",
                new Class<?>[0], Boolean.FALSE, "X.03Xv.LJI (crash-sdk su check)");
        log("installed " + hooks + " hooks");
        try {
            hooks += disableJato(lpparam.classLoader);
        } catch (Throwable t) {
            log("disableJato failed: " + t);
        }
        try {
            hooks += disableMargytLsplant(lpparam.classLoader);
        } catch (Throwable t) {
            log("disableMargytLsplant failed: " + t);
        }
        try {
            hooks += JatoNativeStubs.install(lpparam.classLoader);
        } catch (Throwable t) {
            log("JatoNativeStubs failed: " + t);
        }
        try {
            hooks += JatoJavaStubs.install(lpparam.classLoader);
        } catch (Throwable t) {
            log("JatoJavaStubs failed: " + t);
        }
        try {
            hooks += hookJatoDirectTasks(lpparam.classLoader);
        } catch (Throwable t) {
            log("hookJatoDirectTasks failed: " + t);
        }
        try {
            hooks += hookJatoCompat(lpparam.classLoader);
        } catch (Throwable t) {
            log("hookJatoCompat failed: " + t);
        }
        hooks += hookProbeWatcher(lpparam.classLoader);
        selfTest(lpparam.classLoader);

        if (ENABLE_MONET_THEME) {
            try {
                int themeHooks = ThemeHooks.install(lpparam.classLoader);
                log("installed " + themeHooks + " Monet accent hooks");
            } catch (Throwable t) {
                log("Monet accent hooks failed: " + t);
            }
        }
    }

    /** Material You / M3 Expressive accent recolouring layer (TikTok You style). */
    private static final boolean ENABLE_MONET_THEME = false;

    /**
     * Stops ByteDance JATO from initialising at all (libjato.so patches ART internals:
     * GC blocker, heap params, LOS swap, TLAB, JIT cache and more).
     *
     * Neutralising only GcBlocker delayed the OOM from ~30-90 s to ~6 min, but the heap
     * still got corrupted eventually ("Alloc concurrent mark compact GC freed 0B ...
     * 0% free, 17179869183GB/17179869183GB", target footprint 40 MB, growth limit 512 MB).
     * Blocking JatoXL.init(...) keeps JATO's native ART hooks from being installed.
     */
    private static int disableJato(ClassLoader cl) {
        int n = 0;
        // X.02ka.LIZIZ() is the single gate that loads libjato.so (and every JATO class
        // calls it before touching native methods). Force it to "not loaded".
        Class<?> loader = XposedHelpers.findClassIfExists("X.02ka", cl);
        if (loader != null) {
            n += hookConstantClass(loader, "LIZIZ", new Class<?>[0], Boolean.FALSE,
                    "X.02ka.LIZIZ (jato loader) -> false");
        }
        // X.02kY.LJII(ApplicationInfo) is the early JATO bootstrap that calls the loader.
        Class<?> boot = XposedHelpers.findClassIfExists("X.02kY", cl);
        if (boot != null) {
            Class<?> appInfo = XposedHelpers.findClassIfExists("android.content.pm.ApplicationInfo", cl);
            if (appInfo != null) {
                n += hookConstantClass(boot, "LJII", new Class<?>[]{appInfo}, null,
                        "X.02kY.LJII (jato bootstrap) blocked");
            }
        }
        Class<?> jatoXl = XposedHelpers.findClassIfExists("com.bytedance.common.jato.JatoXL", cl);
        if (jatoXl != null) {
            Class<?> cfg = XposedHelpers.findClassIfExists("com.bytedance.common.jato.JatoXLConfig", cl);
            if (cfg != null) {
                n += hookConstantClass(jatoXl, "init", new Class<?>[]{cfg}, Boolean.FALSE,
                        "JatoXL.init (blocked)");
            }
            n += hookConstantClass(jatoXl, "initInternal", new Class<?>[0], null,
                    "JatoXL.initInternal (blocked)");
            n += hookConstantClass(jatoXl, "isInited", new Class<?>[0], Boolean.FALSE,
                    "JatoXL.isInited -> false");
        }
        Class<?> jato = XposedHelpers.findClassIfExists("com.bytedance.common.jato.Jato", cl);
        if (jato != null) {
            Class<?> dvS = XposedHelpers.findClassIfExists("X.0dvS", cl);
            Class<?> dvP = XposedHelpers.findClassIfExists("X.0dvP", cl);
            if (dvS != null) {
                n += hookConstantClass(jato, "init",
                        new Class<?>[]{Context.class, boolean.class, dvS, java.util.concurrent.ExecutorService.class},
                        null, "Jato.init(4 args) (blocked)");
                if (dvP != null) {
                    n += hookConstantClass(jato, "init",
                            new Class<?>[]{Context.class, boolean.class, dvS, java.util.concurrent.ExecutorService.class, dvP},
                            null, "Jato.init(5 args) (blocked)");
                }
            }
            n += hookConstantClass(jato, "isInited", new Class<?>[0], Boolean.FALSE,
                    "Jato.isInited -> false");
        }
        log("JATO initialisation blocked (" + n + " hooks)");
        return n;
    }

    /**
     * JATO native code is also invoked directly (not through JATO Java wrappers) from a few
     * task/boost classes outside the com.bytedance.common.jato package. With libjato.so left
     * loadable (so early DeviceInfoUtils calls cannot race the module's hook installation and
     * throw UnsatisfiedLinkError), those direct callers must be no-op'ed on the Java side.
     * Hooking run() of the three JATO Lego tasks is safe: they only start JATO optimisations.
     */
    private static int hookJatoDirectTasks(ClassLoader cl) {
        int n = 0;
        String[] tasks = {
                "com.ss.android.ugc.aweme.legoImp.task.JatoBootFinishTask",
                "com.ss.android.ugc.aweme.legoImp.task.JatoInitTask",
                "com.ss.android.ugc.aweme.legoImp.task.ArtSystemOptTask",
        };
        for (String t : tasks) {
            Class<?> c = XposedHelpers.findClassIfExists(t, cl);
            if (c != null) {
                n += hookConstantClass(c, "run", new Class<?>[]{Context.class}, null,
                        t + ".run (JATO task blocked)");
            }
        }
        // obfuscated direct native callers seen in 47.9.3 (TikTok Mod Cloud) / 48.2.1
        Class<?> a = XposedHelpers.findClassIfExists("X.04DQ", cl);
        if (a != null) {
            n += hookConstantClass(a, "run", new Class<?>[0], null, "X.04DQ.run (JitOptions opt blocked)");
        }
        Class<?> b = XposedHelpers.findClassIfExists("X.04Dd", cl);
        if (b != null) {
            n += hookConstantClass(b, "LIZ", new Class<?>[]{int.class, Context.class}, null,
                    "X.04Dd.LIZ (SchedulerNativeHolder init blocked)");
        }
        Class<?> c2 = XposedHelpers.findClassIfExists("X.0VGW", cl);
        if (c2 != null) {
            n += hookConstantClass(c2, "run", new Class<?>[0], null, "X.0VGW.run (MadviseFreeOpt blocked)");
        }
        log("JATO direct task hooks: " + n);
        return n;
    }

    /**
     * MargyT (TikTok 47.9.3 mod) bundles its own LSPlant ART hooker, libmargyhook.so
     * (cat.narezany.margyt.Lsp native bridge: start/hook/unhook/deoptimize).
     *
     * On Evolution X / Android 15 LSPlant hooks Class::SetStatus, ClassLinker::RegisterNative,
     * FixupStaticTrampolines etc. and deadlocks: the main thread and dozens of workers get
     * stuck in art::mirror::Class::SetStatus / ClassLinker::RegisterNative, the splash never
     * finishes, and NPTH later aborts with "SuspendThreadByThreadId timed out:
     * margyt-patches". Taking those ART locks makes the startup HTTPS threads hang too.
     *
     * Lsp.init() is called once from ArtHooks.install(Context). Any non-zero, non-(-1) value
     * makes install() take its own graceful "art hooks failed: N" path (Diary note, no hooks),
     * so libmargyhook is never started. The native methods are stubbed as a second line of
     * defence (and so no UnsatisfiedLinkError is possible).
     */
    private static int disableMargytLsplant(ClassLoader cl) {
        Class<?> lsp = XposedHelpers.findClassIfExists("cat.narezany.margyt.Lsp", cl);
        if (lsp == null) {
            return 0;
        }
        int n = 0;
        n += hookConstantClass(lsp, "init", new Class<?>[0], Integer.valueOf(-9),
                "MargyT Lsp.init (LSPlant blocked)");
        n += hookConstantClass(lsp, "start", new Class<?>[0], Integer.valueOf(-9),
                "MargyT Lsp.start (LSPlant blocked)");
        n += hookConstantClass(lsp, "hook",
                new Class<?>[]{java.lang.reflect.Member.class, Object.class, java.lang.reflect.Method.class},
                null, "MargyT Lsp.hook(3) -> null");
        Class<?> callback = XposedHelpers.findClassIfExists("cat.narezany.margyt.Lsp$Callback", cl);
        if (callback != null) {
            n += hookConstantClass(lsp, "hook",
                    new Class<?>[]{java.lang.reflect.Member.class, callback},
                    Boolean.FALSE, "MargyT Lsp.hook(2) -> false");
        }
        n += hookConstantClass(lsp, "unhook", new Class<?>[]{java.lang.reflect.Member.class},
                Boolean.FALSE, "MargyT Lsp.unhook -> false");
        n += hookConstantClass(lsp, "deoptimize", new Class<?>[]{java.lang.reflect.Member.class},
                Boolean.FALSE, "MargyT Lsp.deoptimize -> false");
        log("MargyT LSPlant disabled (" + n + " hooks)");
        return n;
    }

    /**
     * Compatibility fix for TikTok 48.3.3 on Android 15 custom ROMs.
     *
     * ByteDance JATO (libjato.so) installs a "GC blocker" (GcBlocker / DvmGcBlocker) that
     * patches ART runtime internals. On this ROM its heap accounting underflows
     * ("gcblocker: heap size is too high. cur:-44909456, max:536870912, limit:104857600"),
     * GC stops freeing anything (0% free, freed 0B) and the app aborts with
     * java.lang.OutOfMemoryError in a native JNI thread ~30-90 s after launch.
     * This happens even with all Xposed modules disabled for TikTok.
     *
     * We neutralise the blocker so ART's normal GC keeps running.
     */
    private static int hookJatoCompat(ClassLoader cl) {
        int n = 0;
        Class<?> gcb = XposedHelpers.findClassIfExists(
                "com.bytedance.common.jato.memory.gcblocker.GcBlocker", cl);
        if (gcb != null) {
            n += hookConstantClass(gcb, "LJFF", new Class<?>[0], Boolean.FALSE, "GcBlocker.LJFF (isEnabled)");
            n += hookConstantClass(gcb, "nativeStartBlockGc", new Class<?>[]{int.class},
                    Integer.valueOf(0), "GcBlocker.nativeStartBlockGc");
            n += hookConstantClass(gcb, "nativeStopBlockGc", new Class<?>[]{int.class},
                    null, "GcBlocker.nativeStopBlockGc");
            n += hookConstantClass(gcb, "nativeRequestBlockGc", new Class<?>[]{long.class},
                    null, "GcBlocker.nativeRequestBlockGc");
            n += hookConstantClass(gcb, "nativeSetHeapLimit", new Class<?>[]{boolean.class, int.class},
                    null, "GcBlocker.nativeSetHeapLimit");
            n += hookConstantClass(gcb, "nativeSetIsSupportApex", new Class<?>[]{boolean.class},
                    null, "GcBlocker.nativeSetIsSupportApex");
            n += hookConstantClass(gcb, "nativeSetMaxGcBlockTime", new Class<?>[]{int.class},
                    null, "GcBlocker.nativeSetMaxGcBlockTime");
            n += hookConstantClass(gcb, "nativeCreateToken", new Class<?>[]{boolean.class},
                    Integer.valueOf(0), "GcBlocker.nativeCreateToken");
            n += hookConstantClass(gcb, "nativeReleaseToken", new Class<?>[]{int.class},
                    null, "GcBlocker.nativeReleaseToken");
            log("JATO GcBlocker hooked");
        }
        Class<?> dvm = XposedHelpers.findClassIfExists(
                "com.bytedance.common.jato.memory.gcblocker.DvmGcBlocker", cl);
        if (dvm != null) {
            n += hookConstantClass(dvm, "nativeInit", new Class<?>[0], null, "DvmGcBlocker.nativeInit");
            n += hookConstantClass(dvm, "nativeDalvikStartBlockGc", new Class<?>[0], null,
                    "DvmGcBlocker.nativeDalvikStartBlockGc");
            n += hookConstantClass(dvm, "nativeDalvikStopBlockGc", new Class<?>[0], null,
                    "DvmGcBlocker.nativeDalvikStopBlockGc");
        }
        return n;
    }

    private static int hookConstantClass(Class<?> c, String methodName, Class<?>[] params,
                                         final Object value, final String label) {
        try {
            Method m = XposedHelpers.findMethodExact(c, methodName, params);
            XposedBridge.hookMethod(m, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(value);
                    logOnce(label, label + " -> " + (value == null ? "null" : String.valueOf(value)));
                }
            });
            return 1;
        } catch (Throwable t) {
            log("hook failed " + label + ": " + t);
            return 0;
        }
    }

    /** Logs the first time the Pipo Probe field resolver (X.0Eeo.LIZ) runs. */
    private static int hookProbeWatcher(ClassLoader cl) {
        try {
            Class<?> c = XposedHelpers.findClassIfExists("X.0Eeo", cl);
            if (c == null) {
                return 0;
            }
            XposedBridge.hookAllMethods(c, "LIZ", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    logOnce("probe", "Pipo Probe resolver X.0Eeo.LIZ called (args="
                            + (param.args == null ? 0 : param.args.length) + ")");
                }
            });
            return 1;
        } catch (Throwable t) {
            log("probe watcher failed: " + t);
            return 0;
        }
    }

    /** Calls a few hooked methods to prove the module intercepts them inside TikTok. */
    private static void selfTest(ClassLoader cl) {
        try {
            Class<?> c = XposedHelpers.findClassIfExists("X.0pDc", cl);
            if (c == null) {
                return;
            }
            Method m = XposedHelpers.findMethodExact(c, "LJFF");
            Object r = m.invoke(null);
            log("self-test LJFF()=" + r);
            Method m2 = XposedHelpers.findMethodExact(c, "LJI");
            Object r2 = m2.invoke(null);
            log("self-test LJI()=" + r2);
            Method m3 = XposedHelpers.findMethodExact(c, "LJIJJLI", Context.class);
            Object r3 = m3.invoke(null, new Object[]{null});
            log("self-test LJIJJLI(null)=" + r3);
            Class<?> legacy = XposedHelpers.findClassIfExists("X.06aH", cl);
            if (legacy != null) {
                log("self-test X.06aH.LJJI()=" + XposedHelpers.findMethodExact(legacy, "LJJI").invoke(null));
            }
        } catch (Throwable t) {
            log("self-test failed: " + t);
        }
    }

    // ------------------------------------------------------------------------------------
    // X.0pDc catalog (Pipo Probe environment checks)
    // ------------------------------------------------------------------------------------

    private interface ResultFactory {
        Object create();
    }

    private static int hookCatalog(ClassLoader cl) {
        Class<?> c = XposedHelpers.findClassIfExists("X.0pDc", cl);
        if (c == null) {
            log("X.0pDc not found - TikTok version mismatch?");
            return 0;
        }
        int n = 0;

        // Root signal maps (schemas copied from X.0pDc's own clean/empty return paths).
        n += hookResult(c, "LJ", new Class<?>[]{Context.class},
                new ResultFactory() {
                    public Object create() {
                        return summary("rootPackage", null);
                    }
                }, "root_packages");
        n += hookResult(c, "LJFF", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        return summary("rootPath", null);
                    }
                }, "root_paths");
        n += hookResult(c, "LJI", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        Map<String, Object> m = new LinkedHashMap<String, Object>();
                        m.put("state", "not_detected");
                        m.put("uidZero", "false");
                        return m;
                    }
                }, "su_command");
        n += hookResult(c, "LJIILIIL", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        Map<String, Object> m = new LinkedHashMap<String, Object>();
                        m.put("state", "not_detected");
                        m.put("path", "");
                        return m;
                    }
                }, "which_su");

        // Hook / Xposed / Frida / Substrate map, including /proc/self/maps scan.
        n += hookResult(c, "LIZJ", new Class<?>[]{Context.class},
                new ResultFactory() {
                    public Object create() {
                        return summary("hook", null);
                    }
                }, "hook_framework");
        // System partition mounted read-write.
        n += hookResult(c, "LJIIIZ", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        Map<String, Object> dir = new LinkedHashMap<String, Object>();
                        dir.put("path", "/system");
                        dir.put("writable", Boolean.FALSE);
                        return summary("systemRw", dir);
                    }
                }, "system_rw");
        // QEMU / emulator helper maps.
        n += hookResult(c, "LIZLLL", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        Map<String, Object> m = summary("qemu", null);
                        m.put("roKernelQemu", "");
                        return m;
                    }
                }, "qemu_paths");
        n += hookResult(c, "LIZIZ", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        return summary("cloudPhone", null);
                    }
                }, "cloud_phone_path");
        // LineageOS / third-party ROM jars (X.0pDc.LJIIJ / LJII).
        n += hookResult(c, "LJIIJ", new Class<?>[0],
                new ResultFactory() {
                    public Object create() {
                        return summary("nonAosp", null);
                    }
                }, "third_party_rom_jar");

        // Boolean environment checks.
        n += hookBool(c, "LJIJJLI", new Class<?>[]{Context.class}, "is_hook");
        n += hookBool(c, "LJIILLIIL", new Class<?>[0], "is_bootloader (unlocked)");
        n += hookBool(c, "LJIJ", new Class<?>[]{Context.class}, "is_debugger (adb_enabled)");
        n += hookBool(c, "LJIJI", new Class<?>[]{Context.class}, "is_developer_mode");
        n += hookBool(c, "LJIJJ", new Class<?>[0], "is_emulator");
        n += hookBool(c, "LJJI", new Class<?>[]{Context.class}, "is_multi_app");
        n += hookBool(c, "LJJII", new Class<?>[0], "is_qemu");
        n += hookBool(c, "LJJIII", new Class<?>[0], "is_third_party_roms");
        n += hookBool(c, "LJJIIJZLJL", new Class<?>[]{Context.class}, "is_usb_linking");
        return n;
    }

    private static Map<String, Object> summary(String key, Map<String, Object> extra) {
        Map<String, Object> summary = new LinkedHashMap<String, Object>();
        summary.put("hit", Integer.valueOf(0));
        summary.put("unknown", Integer.valueOf(0));
        summary.put(key, Boolean.FALSE);
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("summary", summary);
        if (extra != null) {
            if ("systemRw".equals(key)) {
                // X.0pDc returns {"summary": {...}, "systemDir": {...}, "items": [...]}.
                result.put("systemDir", extra);
                result.put("items", new ArrayList<Object>());
                return result;
            }
            result.putAll(extra);
        }
        result.put("items", new ArrayList<Object>());
        return result;
    }

    private static int hookBool(Class<?> c, String name, Class<?>[] params, String label) {
        return hookConstant(c.getClassLoader(), c.getName(), name, params, Boolean.FALSE, label);
    }

    private static int hookConstant(ClassLoader cl, String className, String methodName,
                                    Class<?>[] params, final Object value, final String label) {
        try {
            Class<?> c = XposedHelpers.findClassIfExists(className, cl);
            if (c == null) {
                log("class not found: " + className);
                return 0;
            }
            Method m = XposedHelpers.findMethodExact(c, methodName, params);
            XposedBridge.hookMethod(m, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(value);
                    logOnce(label, label + " -> " + value);
                }
            });
            return 1;
        } catch (Throwable t) {
            log("hook failed " + label + ": " + t);
            return 0;
        }
    }

    private static int hookResult(Class<?> c, String methodName, Class<?>[] params,
                                  final ResultFactory factory, final String label) {
        try {
            Method m = XposedHelpers.findMethodExact(c, methodName, params);
            XposedBridge.hookMethod(m, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    Object clean;
                    try {
                        clean = factory.create();
                    } catch (Throwable t) {
                        clean = new LinkedHashMap<String, Object>();
                    }
                    param.setResult(clean);
                    logOnce(label, label + " -> clean result");
                }
            });
            return 1;
        } catch (Throwable t) {
            log("hook failed " + label + ": " + t);
            return 0;
        }
    }

    private static void log(String msg) {
        try {
            XposedBridge.log(TAG + ": " + msg);
        } catch (Throwable ignored) {
        }
        try {
            Log.i(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    private static void logOnce(String key, String msg) {
        synchronized (LOGGED) {
            if (LOGGED.add(key)) {
                log(msg);
            }
        }
    }
}
