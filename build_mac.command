#!/bin/bash
set -e

cd "$(dirname "$0")"

echo "=========================================================="
echo "  XIANXIA CULTIVATION: IMMORTAL SWORD ART (MC 26.3)"
echo "  Tu dong bien dich ma nguon thanh file mod .jar"
echo "=========================================================="
echo ""

# Check Homebrew
if ! command -v brew >/dev/null 2>&1; then
    echo "[!] Chua tim thay Homebrew tren may Mac."
    echo "    Vui long cai Homebrew truoc bang lenh sau trong Terminal:"
    echo '    /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"'
    exit 1
fi

# Check & install OpenJDK 25
if ! brew list openjdk@25 >/dev/null 2>&1; then
    echo "[1/3] Dang cai dat Java 25 (openjdk@25)..."
    brew install openjdk@25
else
    echo "[1/3] Da co Java 25."
fi

export JAVA_HOME="$(brew --prefix openjdk@25)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

# Check & install Gradle
if ! command -v gradle >/dev/null 2>&1; then
    echo "[2/3] Dang cai dat Gradle..."
    brew install gradle
else
    echo "[2/3] Da co Gradle."
fi

echo "[3/3] Dang tai thu vien Minecraft 26.3 & bien dich file .jar (mat khoang 1-3 phut lan dau)..."
gradle build --no-daemon

JAR_FILE=$(find build/libs -maxdepth 1 -name "immortal-sword-art-*.jar" ! -name "*-sources.jar" | head -n 1)

if [ -z "$JAR_FILE" ]; then
    echo "[LOI] Khong tim thay file .jar sau khi build."
    exit 1
fi

cp "$JAR_FILE" "$HOME/Desktop/"
echo ""
echo "=========================================================="
echo "  THANH CONG! File mod da duoc luu ra Desktop:"
echo "  $HOME/Desktop/$(basename "$JAR_FILE")"
echo ""
echo "  Buoc cuoi: Chep file nay + Fabric API 26.3 vao thu muc:"
echo "  ~/Library/Application Support/minecraft/mods"
echo "=========================================================="
