#!/system/bin/sh
EMPTY=/data/local/tmp/tt_jato_empty

if [ ! -f "$EMPTY" ]; then
  : > "$EMPTY"
  chmod 644 "$EMPTY"
fi

for f in /data/app/*/com.zhiliaoapp.musically*/lib/arm64/libjato.so \
         /data/app/*/com.zhiliaoapp.musically*/lib/armeabi-v7a/libjato.so; do
  [ -f "$f" ] || continue
  if grep -q " $f " /proc/mounts 2>/dev/null; then
    continue
  fi
  mount -o bind "$EMPTY" "$f" 2>/dev/null
done
