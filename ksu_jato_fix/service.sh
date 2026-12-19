#!/system/bin/sh
# Keeps the libjato.so bind-mount policy in sync with the installed TikTok base version:
#   versionCode 20248* (48.x: official 48.3.3, TikTok Next 48.2.1) -> mount empty file over libjato.so
#   47.9.3 bases (MargyT, TikTok Mod Cloud)                        -> no mount (unmount if left over)
# The background loop also catches installs/updates that create a new /data/app/... directory.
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

umount_jato() {
  for f in /data/app/*/com.zhiliaoapp.musically*/lib/arm64/libjato.so \
           /data/app/*/com.zhiliaoapp.musically*/lib/armeabi-v7a/libjato.so; do
    [ -f "$f" ] || continue
    if grep -q " $f " /proc/mounts 2>/dev/null; then
      umount "$f" 2>/dev/null
    fi
  done
}

apply() {
  if jato_allowed; then
    mount_jato
  else
    umount_jato
  fi
}

apply

(
  while true; do
    sleep 45
    apply
  done
) &
