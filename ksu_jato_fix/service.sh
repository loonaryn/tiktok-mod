#!/system/bin/sh
# Keeps the libjato.so bind-mount in place. The background loop also catches TikTok
# reinstalls/updates (which create a new /data/app/... directory) without a reboot.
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

(
  while true; do
    sleep 45
    mount_jato
  done
) &
