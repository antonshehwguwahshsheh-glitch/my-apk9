#!/system/bin/sh
# RAGE 1.2.0 — root-инъекция + запуск Xash3D
CS_DIR="$1"
ASSETS="$2"
IP="$3"
PORT="$4"

AMXX="$CS_DIR/addons/amxmodx"
PLUGINS="$AMXX/plugins"
CONFIGS="$AMXX/configs"
INI="$CONFIGS/plugins.ini"

mkdir -p "$PLUGINS" "$CONFIGS"
cp -f "$ASSETS/rage_site.amxx" "$PLUGINS/rage_site.amxx"
cp -f "$ASSETS/rage_site.cfg"  "$CONFIGS/rage_site.cfg"

if ! grep -q "rage_site.amxx" "$INI" 2>/dev/null; then
    echo "rage_site.amxx" >> "$INI"
fi

chmod 644 "$PLUGINS/rage_site.amxx" \
          "$CONFIGS/rage_site.cfg" \
          "$INI"

PKG="su.xash.engine"
am start -n "$PKG/$PKG.XashActivity" \
    --es argv "-game cstrike +connect $IP:$PORT" >/dev/null 2>&1

echo "[RAGE] injected + connected $IP:$PORT"
