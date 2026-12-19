package com.tiktokmod.rootguard;

import android.app.AndroidAppHelper;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Allocation-free Material You accent tint layer (TikTok You style colour remap).
 *
 * Only int colours are remapped, in place, with no new objects created for the UI
 * apart from a boxed Integer when a colour actually changes. ColorStateList objects
 * are deliberately NOT recreated: doing that on every setTextColor/setTintList call in
 * the feed caused heavy Java-heap growth (OutOfMemoryError in native threads ~80 s
 * after launch).
 */
final class ThemeHooks {

    /** Brand colours used by TikTok (opaque ARGB), copied from TikTok You's ThemeHelper. */
    private static final int[] BRAND_COLORS = {
            -119723, -185258, -65456, -14625300, -185259, -115876, -14707291, -10769679,
            -14625557, -10439938, -775342, -50340, -106644, -111558, -10540250, -46022,
            -16733196, -15814409, -15615276, -15482907, -14826819, -14821531, -8128513,
            -119723, -50314, -54187, -10087902, -181158, -1431475, -119980
    };

    private static volatile int sAccent = 0;
    private static volatile boolean sResolved = false;
    private static boolean sResolving = false;

    private ThemeHooks() {
    }

    static int install(ClassLoader cl) {
        int n = 0;
        // Setters receiving an int colour: remap the argument in place.
        n += beforeInt("android.graphics.Paint", "setColor", cl, 0);
        n += beforeInt("android.view.View", "setBackgroundColor", cl, 0);
        n += beforeInt("android.widget.TextView", "setTextColor", cl, 0);
        n += beforeInt("android.graphics.drawable.GradientDrawable", "setColor", cl, 0);
        n += beforeInt("android.graphics.drawable.GradientDrawable", "setStroke", cl, 1);
        n += beforeInt("android.graphics.drawable.Drawable", "setTint", cl, 0);
        n += beforeInt("android.widget.ImageView", "setColorFilter", cl, 0);

        // Getters returning an int colour: remap the result.
        n += afterInt("android.graphics.Color", "parseColor", cl);
        n += afterInt("android.content.res.Resources", "getColor", cl);
        n += afterInt("android.content.Context", "getColor", cl);
        n += afterInt("android.content.res.TypedArray", "getColor", cl);

        Class<?> contextCompat = XposedHelpers.findClassIfExists("androidx.core.content.ContextCompat", cl);
        if (contextCompat != null) {
            n += hookAllAfterInt(contextCompat, "getColor");
        }
        Class<?> resourcesCompat = XposedHelpers.findClassIfExists("androidx.core.content.res.ResourcesCompat", cl);
        if (resourcesCompat != null) {
            n += hookAllAfterInt(resourcesCompat, "getColor");
        }
        Class<?> drawableCompat = XposedHelpers.findClassIfExists("androidx.core.graphics.drawable.DrawableCompat", cl);
        if (drawableCompat != null) {
            n += beforeIntClass(drawableCompat, "setTint", 1);
        }
        return n;
    }

    private static int beforeInt(String className, String methodName, ClassLoader cl, final int argIndex) {
        try {
            Class<?> c = XposedHelpers.findClassIfExists(className, cl);
            if (c == null) {
                return 0;
            }
            return beforeIntClass(c, methodName, argIndex);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int beforeIntClass(Class<?> c, String methodName, final int argIndex) {
        try {
            XposedBridge.hookAllMethods(c, methodName, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (param.args == null || param.args.length <= argIndex) {
                        return;
                    }
                    Object a = param.args[argIndex];
                    if (a instanceof Integer) {
                        int color = ((Integer) a).intValue();
                        int mapped = remap(color);
                        if (mapped != color) {
                            param.args[argIndex] = Integer.valueOf(mapped);
                        }
                    }
                }
            });
            return 1;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int afterInt(String className, String methodName, ClassLoader cl) {
        try {
            Class<?> c = XposedHelpers.findClassIfExists(className, cl);
            if (c == null) {
                return 0;
            }
            return hookAllAfterInt(c, methodName);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int hookAllAfterInt(Class<?> c, String methodName) {
        try {
            XposedBridge.hookAllMethods(c, methodName, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    Object r = param.getResult();
                    if (r instanceof Integer) {
                        int color = ((Integer) r).intValue();
                        int mapped = remap(color);
                        if (mapped != color) {
                            param.setResult(Integer.valueOf(mapped));
                        }
                    }
                }
            });
            return 1;
        } catch (Throwable t) {
            return 0;
        }
    }

    // ------------------------------------------------------------------------------------
    // Colour remapping (same rules as TikTok You Z.zh.a(int))
    // ------------------------------------------------------------------------------------

    private static int remap(int color) {
        if (sResolving || color == 0 || color == Color.BLACK) {
            return color;
        }
        int alpha = (color >>> 24) & 0xFF;
        if (alpha == 0) {
            return color;
        }
        int opaque = 0xFF000000 | color;
        for (int brand : BRAND_COLORS) {
            if (opaque == brand) {
                return withAccent(alpha);
            }
        }
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        if (r >= 160 && r - Math.max(g, b) >= 48) {
            return withAccent(alpha);
        }
        return color;
    }

    private static int withAccent(int alpha) {
        int accent = getAccent();
        if (accent == 0) {
            return 0;
        }
        return (alpha << 24) | (accent & 0xFFFFFF);
    }

    private static int getAccent() {
        if (sResolved) {
            return sAccent;
        }
        try {
            Context ctx = AndroidAppHelper.currentApplication();
            if (ctx == null) {
                return 0;
            }
            boolean old = sResolving;
            sResolving = true;
            try {
                Resources res = ctx.getResources();
                String[] names = {
                        "system_accent1_500", "system_accent1_600",
                        "system_accent2_500", "system_accent3_500"
                };
                int accent = 0;
                for (String name : names) {
                    int id = res.getIdentifier(name, "color", "android");
                    if (id != 0) {
                        accent = res.getColor(id, ctx.getTheme());
                        break;
                    }
                }
                if (accent == 0) {
                    accent = 0xFF6750A4; // Material 3 baseline primary
                }
                sAccent = accent;
                sResolved = true;
                log("Monet accent resolved: #" + Integer.toHexString(accent));
                return accent;
            } finally {
                sResolving = old;
            }
        } catch (Throwable t) {
            return 0;
        }
    }

    private static void log(String msg) {
        try {
            XposedBridge.log("TikTokRootGuard: " + msg);
        } catch (Throwable ignored) {
        }
    }
}
