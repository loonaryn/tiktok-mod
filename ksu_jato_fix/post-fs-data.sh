#!/system/bin/sh
# Blocks libjato.so ONLY for TikTok 48.x bases (official 48.3.3, TikTok Next 48.2.1):
# there some JATO native code is called outside com.bytedance.common.jato wrappers, so the
# Xposed module's Java stubs alone are not enough.
#
# On 47.9.3 bases (MargyT, TikTok Mod Cloud) the library is deliberately left loadable:
# an early DeviceInfoUtils.nGetArtApexVersion() call can race Xposed module injection, and
# with libjato.so blocked it throws UnsatisfiedLinkError and kills the process. JATO is
# neutralised there by JatoJavaStubs (109 Java wrappers) + hookJatoDirectTasks instead.
#
# The empty file lives in /data/local/tmp (not /data/adb): KernelSU strips mounts whose
# source is under /data/adb from app mount namespaces.
EMPTY=/data/local/tmp/tt_jato_empty

if [ ! -f "$EMPTY" ]; then
  : > "$EMPTY"
  chmod 644 "$EMPTY"
fi

jato_allowed() {
  vc=$(grep '^com.zhiliaoapp.musically ' /data/system/packages.list 2>/dev/null | awk '{print $8}')
  case "$vc" in
    20248*) return 0 ;;
    *) return 1 ;;
  esac
}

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

if jato_allowed; then
  mount_jato
fi
