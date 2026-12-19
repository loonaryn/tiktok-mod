package com.tiktokmod.rootguard;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.ArrayList;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Auto-generated from TikTok 48.3.3 DEX: every native method declared in
 * com.bytedance.common.jato.* (libjato.so). With libjato.so blocked by the KernelSU
 * bind-mount module, these methods would throw UnsatisfiedLinkError when TikTok calls
 * them. We stub them with harmless default results instead (false / 0 / null).
 */
final class JatoNativeStubs {
    private static final String LOG_TAG = "TikTokRootGuard";

    private JatoNativeStubs() {
    }

    static int install(ClassLoader cl) {
        int n = 0;
        n += stub(cl, "com.bytedance.common.jato.boost.PosionDeadObjectOpt", "nBypassPoisonDeadObjects", "");
        n += stub(cl, "com.bytedance.common.jato.scheduler.ClassVisiblyInitializedOpt", "enable", "");
        n += stub(cl, "com.bytedance.common.jato.scheduler.ClassVisiblyInitializedOpt", "setMax", "I");
        n += stub(cl, "com.bytedance.common.jato.scheduler.ClassVisiblyInitializedOpt", "setUseMembarrier", "Z");
        n += stub(cl, "com.bytedance.common.jato.gfx.GLBoost", "nativePromote", "[I");
        n += stub(cl, "com.bytedance.common.jato.boost.CommonIoOpt", "nResetIoPriority", "");
        n += stub(cl, "com.bytedance.common.jato.boost.CommonIoOpt", "nResetIoPriorityByTid", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.CommonIoOpt", "nSetIoPriority", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.CommonIoOpt", "nSetIoPriorityByTid", "III");
        n += stub(cl, "com.bytedance.common.jato.boost.CommonIoOpt", "nativeInit", "[Ljava/lang/String;[Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.boost.DecodeJObjectOpt", "nOptimizeDecodeJObject", "");
        n += stub(cl, "com.bytedance.common.jato.boost.HiddenApiOpt", "nOptimize", "");
        n += stub(cl, "com.bytedance.common.jato.boost.MutexOpt", "exclusiveLockSpinOptInternal", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.SignalStackOpt", "signalStackOptInternal", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.ThrowableUnwindOpt", "optimizeFileExistUnwind", "");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.PriorityManagerV2", "fetchRenderThreadTid", "");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.PriorityManagerV2", "getRenderThreadTid", "");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.PriorityManagerV2", "nativeResetPriority", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.PriorityManagerV2", "nativeSetPriority", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ThreadAttrFixer", "nativeFixThreadAttrInherited", "Z");
        n += stub(cl, "com.bytedance.common.jato.gfx.HwuiBoost", "nativeBoost", "ZZ");
        n += stub(cl, "com.bytedance.common.jato.gfx.RenderThreadUnblockOpt", "nativeUnblockRenderThreadTask", "I");
        n += stub(cl, "com.bytedance.common.jato.jit.JitNterpHotnessOpt", "setJitHotness", "I");
        n += stub(cl, "com.bytedance.common.jato.lock.LockMaxSpinsOpt", "nativeSetMaxSpins", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.HeapGcParamsOpt", "nativeAdjustHeapGcParameters", "JJD");
        n += stub(cl, "com.bytedance.common.jato.memory.LosSwapOpt", "init", "Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.memory.LosSwapOpt", "reclaim", "");
        n += stub(cl, "com.bytedance.common.jato.memory.LosSwapOpt", "swap", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.MadviseFreeOpt", "replaceDontNeedToFree", "");
        n += stub(cl, "com.bytedance.common.jato.memory.TlabOpt", "nativeDisableExpandTlab", "");
        n += stub(cl, "com.bytedance.common.jato.memory.TlabOpt", "nativeExpandTlab", "[Ljava/lang/String;[II");
        n += stub(cl, "com.bytedance.common.jato.soload.DlopenPriorityManager", "nGuardDlopenThreadPriority", "IZ");
        n += stub(cl, "com.bytedance.common.jato.soload.StaticJNIOpt", "nativeInitStaticJNIOpt", "");
        n += stub(cl, "com.bytedance.common.jato.soload.StaticJNIOpt", "nativeLoadMethodProfile", "Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.dex.DexTricksNativeHolder", "dvmVerifyEnableNative", "");
        n += stub(cl, "com.bytedance.common.jato.dex.DexTricksNativeHolder", "dvmVerifyNoneNative", "");
        n += stub(cl, "com.bytedance.common.jato.dex.DexTricksNativeHolder", "verifyEnableAbove15Native", "");
        n += stub(cl, "com.bytedance.common.jato.dex.DexTricksNativeHolder", "verifyEnableNative", "");
        n += stub(cl, "com.bytedance.common.jato.dex.DexTricksNativeHolder", "verifyNoneAbove15Native", "");
        n += stub(cl, "com.bytedance.common.jato.dex.DexTricksNativeHolder", "verifyNoneNative", "I");
        n += stub(cl, "com.bytedance.common.jato.util.DeviceInfoUtils", "nGetArtApexVersion", "");
        n += stub(cl, "com.bytedance.common.jato.util.DeviceInfoUtils", "nGetMemSizeInternal", "");
        n += stub(cl, "com.bytedance.common.jato.boost.MalloptOptimizer", "nMalloptOptimize", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.MalloptOptimizer", "nMalloptTuning", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt3", "mlockCodeItem", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt3", "munlockCodeItem", "");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt3", "munlockInBackground", "");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt3", "prePageFaultInner", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt3", "reclaimCodeItem", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt3", "reclaimPluginCodeItem", "ILjava/lang/String;Ljava/lang/ClassLoader;");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt4", "mlockCodeOdex", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt4", "munlockCodeOdex", "");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt4", "munlockInBackground", "");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt4", "prePageFaultInner", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt4", "reclaimCodeOdex", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt", "mlockCodeItem", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt", "munlockInBackground", "");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt", "prePageFaultInner", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.PrePageFaultOpt", "reclaimCodeItem", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.RemoveWaitingForGCOpt", "nEnable", "Z");
        n += stub(cl, "com.bytedance.common.jato.boost.TextureOpt", "nativeUnblockJNISurfaceTexture", "");
        n += stub(cl, "com.bytedance.common.jato.boost.WaitingForGCBoost", "nBoost", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.WaitingForGCBoost", "nUnboost", "");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ThreadPrioProtector", "addThreadPrioProtect", "III");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ThreadPrioProtector", "nativeInit", "");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ThreadPrioProtector", "setPrioProtectEnabled", "Z");
        n += stub(cl, "com.bytedance.common.jato.classlinker.AnnotationResolvingOpt", "nativeOptimize", "");
        n += stub(cl, "com.bytedance.common.jato.fastnative.FastNative", "getMethodsNative", "[Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.fastnative.FastNative", "nativeModifyFastNativeInner", "[Ljava/lang/reflect/Method;ZZ");
        n += stub(cl, "com.bytedance.common.jato.gfx.BufferBarrier", "nativeBegin", "");
        n += stub(cl, "com.bytedance.common.jato.gfx.BufferBarrier", "nativeEnd", "");
        n += stub(cl, "com.bytedance.common.jato.gfx.BufferBarrier", "nativeHookLogs", "");
        n += stub(cl, "com.bytedance.common.jato.gfx.BufferBarrier", "nativeInit", "");
        n += stub(cl, "com.bytedance.common.jato.gfx.RenderThreadOpt", "nativeChangeRenderPipelineType", "Z");
        n += stub(cl, "com.bytedance.common.jato.gfx.RenderThreadOpt", "nativePinImagesOpt", "");
        n += stub(cl, "com.bytedance.common.jato.gfx.RenderThreadOpt", "nativeResourceCacheOpt", "I");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheExpand", "enableSmallPattern", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheExpand", "keepAlive", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheExpand", "testSmallPattern", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheGc", "disable", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheGc", "enable", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheGc", "isEnable", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCompiler", "nativeCompile", "IJLjava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCompiler", "nativeForceSaveProfile", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCompiler", "nativeHookProfileSaverBug", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileInfo", "createProfileForMethod", "Ljava/lang/reflect/Method;[I[Ljava/lang/Class;");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileInfo", "forceSaveProfile", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileInfo", "getMethod", "Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileInfo", "init", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileInfo", "jitMethod", "Ljava/lang/reflect/Method;");
        n += stub(cl, "com.bytedance.common.jato.logcut.LogCut", "initLogCutInternal", "II");
        n += stub(cl, "com.bytedance.common.jato.logcut.LogCut", "logCutStartInternal", "");
        n += stub(cl, "com.bytedance.common.jato.logcut.LogCut", "logCutStopInternal", "");
        n += stub(cl, "com.bytedance.common.jato.memory.HeapReferenceCutter", "nCutReference", "[Ljava/lang/Object;");
        n += stub(cl, "com.bytedance.common.jato.memory.HeapReferenceCutter", "nReplaceReference", "[Ljava/lang/Object;[Ljava/lang/Object;");
        n += stub(cl, "com.bytedance.common.jato.memory.LeakRepair.RenderNodeReclaimer", "nativeInitRenderNodeReclaim", "JLjava/lang/reflect/Method;Z");
        n += stub(cl, "com.bytedance.common.jato.memory.LessMadviseOpt", "nAddLessMadviseFileName", "Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.memory.LessMadviseOpt", "nSetLessMadviseEnabled", "Z");
        n += stub(cl, "com.bytedance.common.jato.memory.StringCacheOpt", "doStringCache", "Z[Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.memory.WeakRefUnblockOpt", "init", "");
        n += stub(cl, "com.bytedance.common.jato.memory.YoungGcOpt", "doYoungGcOpt", "D");
        n += stub(cl, "com.bytedance.common.jato.shrinker.MemTrim", "trimVdex", "");
        n += stub(cl, "com.bytedance.common.jato.soload.SoLoad", "dlopenInternal", "Ljava/lang/String;Z");
        n += stub(cl, "com.bytedance.common.jato.soload.SoLoad", "initSoLoadInternal", "I");
        n += stub(cl, "com.bytedance.common.jato.soload.SoLoad", "soLoadOptStartInternal", "");
        n += stub(cl, "com.bytedance.common.jato.soload.SoLoad", "soLoadOptStopInternal", "");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeGetAllThreadInfo", "Z");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeGetThreadStats", "I");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeGetThreadTid", "Ljava/lang/Thread;");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeResumeThread", "I");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeResumeThreadByName", "Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeSuspendThread", "I");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadNative", "nativeSuspendThreadByName", "Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.util.ViewMethodInvokeHelper", "getViewConstructMethod", "Ljava/lang/Class;");
        n += stub(cl, "com.bytedance.common.jato.util.ViewMethodInvokeHelper", "invokeViewConstruct", "Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;");
        n += stub(cl, "com.bytedance.common.jato.boost.BlackDenseRegionThresholdOpt", "nResetBlackDenseRegionThreshold", "");
        n += stub(cl, "com.bytedance.common.jato.boost.BlackDenseRegionThresholdOpt", "nSetBlackDenseRegionThreshold", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.GCOptionOpt", "adjustGCOption", "IJJ");
        n += stub(cl, "com.bytedance.common.jato.boost.GCOptionOpt", "adjustGCOptionEnd", "IZZ");
        n += stub(cl, "com.bytedance.common.jato.boost.GCOptionOpt", "adjustGCOptionStart", "IZJZJ");
        n += stub(cl, "com.bytedance.common.jato.boost.RSpaceLiveRatioOpt", "nRegionSpaceLiveRatioOpt", "II");
        n += stub(cl, "com.bytedance.common.jato.boost.RSpaceLiveRatioOpt", "nResetRegionSpaceLiveRatioOpt", "");
        n += stub(cl, "com.bytedance.common.jato.leakpath.ObjectLeakPathFinder", "nativeFindReferencePaths", "[Ljava/lang/ref/Reference;");
        n += stub(cl, "com.bytedance.common.jato.leakpath.ObjectLeakPathFinder", "nativeFindReferencePathsInForkChild", "[Ljava/lang/ref/Reference;");
        n += stub(cl, "com.bytedance.common.jato.memory.MemoryDeterioration", "freeMemory", "J");
        n += stub(cl, "com.bytedance.common.jato.memory.MemoryDeterioration", "mallocMemory", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.MemoryTrimmer", "nTrim", "Ljava/lang/String;FZZZZ");
        n += stub(cl, "com.bytedance.common.jato.util.NativeSymbolQueryTool", "nativeDlsymResult", "Ljava/lang/String;Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.boost.CpusetManager", "resetCpuSetTid", "I");
        n += stub(cl, "com.bytedance.common.jato.boost.CpusetManager", "setCpuSetTid", "I[I");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ProcTidFetcher", "nativeFetchThreadTid", "[Ljava/lang/String;[I");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ProcTidFetcher", "nativeHookMonitorThreadName", "[Ljava/lang/String;Lcom/bytedance/common/jato/boost/sched/ProcTidFetcher$MonitorCallback;");
        n += stub(cl, "com.bytedance.common.jato.boost.sched.ProcTidFetcher", "nativeStopHookMonitorThreadName", "");
        n += stub(cl, "com.bytedance.common.jato.gfx.GLESInitBoost", "nativeBoost", "Z");
        n += stub(cl, "com.bytedance.common.jato.interpreter.InterpreterBridge", "initInterpreterBridgeInternal", "I");
        n += stub(cl, "com.bytedance.common.jato.jit.JitOptions", "compilerOptionsSupport14", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitOptions", "getCompileThreshold", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitOptions", "getJitTaskCount", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitOptions", "setCompileThreshold", "IIIII");
        n += stub(cl, "com.bytedance.common.jato.jit.JitOptions", "setCompilerOptions", "[Ljava/lang/String;");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeCreateToken", "Z");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeReleaseToken", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeRequestBlockGc", "J");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeSetHeapLimit", "ZI");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeSetIsSupportApex", "Z");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeSetMaxGcBlockTime", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeStartBlockGc", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.GcBlocker", "nativeStopBlockGc", "I");
        n += stub(cl, "com.bytedance.common.jato.scheduler.SchedulerNativeHolder", "nativeInit", "IILandroid/content/Context;");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadSuspendTimeout", "setSuspendTimeoutInSeconds", "J");
        n += stub(cl, "com.bytedance.common.jato.threads.ThreadSuspendTimeout", "setSuspendTimeoutInSecondsSync", "J");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.DvmGcBlocker", "nativeDalvikStartBlockGc", "");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.DvmGcBlocker", "nativeDalvikStopBlockGc", "");
        n += stub(cl, "com.bytedance.common.jato.memory.gcblocker.DvmGcBlocker", "nativeInit", "");
        n += stub(cl, "com.bytedance.common.jato.boost.GCThreadOpt", "nIncreaseGCThreadPrio", "IIZ");
        n += stub(cl, "com.bytedance.common.jato.boost.GCThreadOpt", "nSetGCThreadPriorityWhenBlockGC", "II");
        n += stub(cl, "com.bytedance.common.jato.shrinker.ShrinkerNativeHolder", "shrinkHeapNative", "I");
        n += stub(cl, "com.bytedance.common.jato.shrinker.ShrinkerNativeHolder", "shrinkMallocNative", "III");
        n += stub(cl, "com.bytedance.common.jato.shrinker.ShrinkerNativeHolder", "shrinkRegionNative", "I");
        n += stub(cl, "com.bytedance.common.jato.shrinker.ShrinkerNativeHolder", "shrinkWebviewNative", "");
        n += stub(cl, "com.bytedance.common.jato.boost.HandleGetEnvOpt", "nativeInit", "");
        n += stub(cl, "com.bytedance.common.jato.exception.ExceptionManager", "nativeStartExceptionHandling", "[Lcom/bytedance/common/jato/exception/ExceptionManager$ExceptionRule;Lcom/bytedance/common/jato/exception/ExceptionManager$ExceptionOccurredCallback;");
        n += stub(cl, "com.bytedance.common.jato.memory.MinFreeHeapOpt", "nativeSetMinFreeHeapPecent", "D");
        n += stub(cl, "com.bytedance.common.jato.memory.NonMovingSpaceOpt", "optimizeNonMovingSpace", "II");
        n += stub(cl, "com.bytedance.common.jato.memory.NonMovingSpaceOpt", "printHeapStatus", "");
        n += stub(cl, "com.bytedance.common.jato.memory.ResourceMetricCollector", "nativeGetMallocInfo", "[J");
        n += stub(cl, "com.bytedance.common.jato.memory.purge.NativeCodePageout", "nativeIsSupported", "");
        n += stub(cl, "com.bytedance.common.jato.memory.purge.NativeCodePageout", "nativePageoutFileBackedCode", "Z");
        n += stub(cl, "com.bytedance.common.jato.memory.purge.NativeScudoPurge", "nativePurgeAll", "");
        n += stub(cl, "com.bytedance.common.jato.boost.MemoryManager", "nativePagePreFault", "IIZZ");
        n += stub(cl, "com.bytedance.common.jato.debug.DebugOptimizer", "closeInstrumentationCrashFix", "");
        n += stub(cl, "com.bytedance.common.jato.debug.DebugOptimizer", "openInstrumentationCrashFix", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitSuspend", "getJitDumpNativeMethod", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitSuspend", "nativeBegin", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitSuspend", "nativeEnableJitDump", "I");
        n += stub(cl, "com.bytedance.common.jato.jit.JitSuspend", "nativeEnd", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitSuspend", "nativeInit", "");
        n += stub(cl, "com.bytedance.common.jato.util.JniHookHelper", "reservedForNativeOffset", "");
        n += stub(cl, "com.bytedance.common.jato.boost.SoftReferenceLruOpt", "nEnable", "JI");
        n += stub(cl, "com.bytedance.common.jato.boost.SoftReferenceLruOpt", "nEnableV2", "JI");
        n += stub(cl, "com.bytedance.common.jato.jit.JitBlock", "initJitBlockInternal", "IZ");
        n += stub(cl, "com.bytedance.common.jato.jit.JitBlock", "lightJitBlockStartInternal", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitBlock", "lightJitBlockStopInternal", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitBlock", "nativeSetInterval", "J");
        n += stub(cl, "com.bytedance.common.jato.jit.JitBlock", "nativeSetPriority", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "getLargeObjectAllocatedBytes", "");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "nativeExcludeLOS", "");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "nativeExcludeLOSHonorAndroid16", "");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "nativeSetLargeObjectThreshold", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "nativeSetLargeObjectThresholdByByteSize", "I");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "nativeUseNewFree", "");
        n += stub(cl, "com.bytedance.common.jato.memory.los.HeapLargeObjectExclusion", "needGcBlock", "Z");
        n += stub(cl, "com.bytedance.common.jato.scheduler.ClassVisiblyInitializedOptV2", "enable", "I");
        n += stub(cl, "com.bytedance.common.jato.scheduler.ClassVisiblyInitializedOptV2", "getStats", "");
        n += stub(cl, "com.bytedance.common.jato.scheduler.ClassVisiblyInitializedOptV2", "setUseMembarrier", "Z");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "getStats", "[J");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "init", "IIJJZZZJ");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "isInited", "");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "resume", "");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "sendTestRandomAcks", "I");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "setInputReceiverCallbackEnabled", "Z");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "setTimeoutAckCallbackEnabled", "Z");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "start", "");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "stop", "");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "suspend", "");
        n += stub(cl, "com.bytedance.common.jato.anr.input.NativeHelper", "updateMainThreadAliveTime", "J");
        n += stub(cl, "com.bytedance.common.jato.logcut.LogcutV2", "initLogCutInternal", "II");
        n += stub(cl, "com.bytedance.common.jato.logcut.LogcutV2", "startLogcut", "I");
        n += stub(cl, "com.bytedance.common.jato.logcut.LogcutV2", "stopLogcut", "");
        n += stub(cl, "com.bytedance.common.jato.memory.SweepInterpreterCacheOpt", "enable", "");
        n += stub(cl, "com.bytedance.common.jato.gc.GCMonitor", "init", "I");
        n += stub(cl, "com.bytedance.common.jato.gc.GCMonitor", "notifyJavaCallbackCountChange", "IIII");
        n += stub(cl, "com.bytedance.common.jato.gc.GCMonitor", "registerCallbackPtr", "JJJZ");
        n += stub(cl, "com.bytedance.common.jato.gc.GCMonitor", "setForceClearSoft", "Z");
        n += stub(cl, "com.bytedance.common.jato.gc.GCMonitor", "unregisterCallbackPtr", "JJJZ");
        n += stub(cl, "com.bytedance.common.jato.gc.GCMonitor", "initNotificationInWorkingThread", "");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheMProtectOpt", "nStartPharse1", "JJ");
        n += stub(cl, "com.bytedance.common.jato.jit.JitCodeCacheMProtectOpt", "nStartPharse2", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileSaverOpt", "disableInlineCache", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileSaverOpt", "enableInlineCache", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileSaverOpt", "nSaveProfileInBg", "");
        n += stub(cl, "com.bytedance.common.jato.jit.ProfileSaverOpt", "profileSaveBackup", "");
        n += stub(cl, "com.bytedance.common.jato.boost.DexCacheExpandOpt", "checkHitExpand", "");
        n += stub(cl, "com.bytedance.common.jato.boost.DexCacheExpandOpt", "expandInner", "Ljava/lang/ClassLoader;IIII");
        n += stub(cl, "com.bytedance.common.jato.gfx.GraphicsUtil", "nativeEnableResourceCleanup", "");
        try { XposedBridge.log(LOG_TAG + ": JATO native stubs installed: " + n); } catch (Throwable ignored) {}
        return n;
    }

    private static int stub(ClassLoader cl, String className, String methodName, String paramDesc) {
        try {
            Class<?> c = XposedHelpers.findClassIfExists(className, cl);
            if (c == null) {
                return 0;
            }
            Method m = XposedHelpers.findMethodExact(c, methodName, params(paramDesc, cl));
            final Object def = defaultValue(m.getReturnType());
            XposedBridge.hookMethod(m, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    param.setResult(def);
                }
            });
            return 1;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == void.class) return null;
        if (type == boolean.class) return Boolean.FALSE;
        if (type == int.class || type == short.class || type == byte.class || type == char.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0f);
        if (type == double.class) return Double.valueOf(0d);
        return null;
    }

    private static Class<?>[] params(String desc, ClassLoader cl) throws Exception {
        ArrayList<Class<?>> out = new ArrayList<Class<?>>();
        int i = 0;
        while (i < desc.length()) {
            int start = i;
            while (desc.charAt(i) == '[') i++;
            if (desc.charAt(i) == 'L') {
                i = desc.indexOf(';', i) + 1;
            } else {
                i++;
            }
            out.add(classFor(desc.substring(start, i), cl));
        }
        return out.toArray(new Class<?>[0]);
    }

    private static Class<?> classFor(String d, ClassLoader cl) throws Exception {
        if (d.equals("I")) return int.class;
        if (d.equals("Z")) return boolean.class;
        if (d.equals("J")) return long.class;
        if (d.equals("D")) return double.class;
        if (d.equals("F")) return float.class;
        if (d.equals("B")) return byte.class;
        if (d.equals("S")) return short.class;
        if (d.equals("C")) return char.class;
        if (d.equals("V")) return void.class;
        if (d.startsWith("[")) {
            Class<?> comp = classFor(d.substring(1), cl);
            return Array.newInstance(comp, 0).getClass();
        }
        return Class.forName(d.substring(1, d.length() - 1).replace('/', '.'), false, cl);
    }
}
