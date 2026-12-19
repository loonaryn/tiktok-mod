#!/system/bin/sh
# Blocks ByteDance JATO native library for TikTok (com.zhiliaoapp.musically).
# JATO patches ART internals (GC blocker, LOS threshold, interpreter cache, etc.) and
# corrupts ART heap accounting on Android 15 custom ROMs -> OutOfMemoryError crash.
#
# NOTE: the empty file lives in /data/local/tmp on purpose. KernelSU's isolated mount
# namespace strips mounts whose source is under /data/adb/modules (or /data/adb), so a
# source inside the module directory is invisible to app processes.
EMPTY=/data/local/tmp/tt_jato_empty

if [ ! -f "$EMPTY" ]; then
  : > "$EMPTY"
  chmod 644 "$EMPTY"
fi

mount_jato() {
  for f in /data/app/*/com.zhiliaoapp.musically*/lib/arm64/libjato.so \
           /data/app/*/com.zhiliaoapp.musically*/lib/armeabi-v7a/libjato.so; do
    [ -f "$f" ] || continue
    if grep -q " $f " /proc/mounts 2>/dev/null; then
      continue
    fi
    mount -o bind "$EMPTY" "$f" 2>/dev/null
  done
}

mount_jato
