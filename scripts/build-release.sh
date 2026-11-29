#!/usr/bin/env bash
set -euo pipefail

# ==============================================================================
# Build Script Rilis — Mini Inventory Manager (Linux / macOS)
# Penggunaan: ./scripts/build-release.sh [versi]
# Contoh    : ./scripts/build-release.sh v1.0.0
# ==============================================================================

VERSION="${1:-v1.0.0}"
APP_NAME="MiniInventoryManager"
MAIN_CLASS="com.inventory.Main"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$PROJECT_ROOT"

# 1. Temukan alat JDK (javac & jar)
resolve_jdk_tool() {
    local tool="$1"
    if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/${tool}" ]]; then
        echo "${JAVA_HOME}/bin/${tool}"
        return 0
    fi
    if command -v "$tool" >/dev/null 2>&1; then
        command -v "$tool"
        return 0
    fi
    local candidate
    for candidate in \
        "$HOME"/.jdks/*/bin/"$tool" \
        /usr/lib/jvm/*/bin/"$tool" \
        /opt/*/jbr/bin/"$tool"; do
        if [[ -x "$candidate" ]]; then
            echo "$candidate"
            return 0
        fi
    done
    return 1
}

JAVAC_BIN="$(resolve_jdk_tool javac || true)"
JAR_BIN="$(resolve_jdk_tool jar || true)"

if [[ -z "$JAVAC_BIN" || -z "$JAR_BIN" ]]; then
    echo "[ERROR] JDK (javac/jar) tidak ditemukan. Pastikan Java JDK terpasang atau set JAVA_HOME." >&2
    exit 1
fi

JAVAC_VERSION_OUTPUT="$("$JAVAC_BIN" -version 2>&1)"
JDK_MAJOR="$(echo "$JAVAC_VERSION_OUTPUT" | sed -E 's/^javac ([0-9]+).*/\1/')"

RELEASE_ARGS=()
if [[ "$JDK_MAJOR" =~ ^[0-9]+$ ]]; then
    if (( JDK_MAJOR >= 17 )); then
        RELEASE_ARGS=(--release 17)
    elif (( JDK_MAJOR >= 11 )); then
        RELEASE_ARGS=(--release "$JDK_MAJOR")
    fi
fi

echo "==> Membangun rilis ${APP_NAME} ${VERSION}"
echo "    JDK Compiler : ${JAVAC_VERSION_OUTPUT} (${JAVAC_BIN})"
if (( ${#RELEASE_ARGS[@]} > 0 )); then
    echo "    Target Bytecode: Java ${RELEASE_ARGS[1]}"
fi

# 2. Bersihkan folder output lama
echo "==> Membersihkan folder bin/ dan dist/..."
rm -rf bin dist
mkdir -p bin dist

# 3. Kompilasi seluruh file .java di src/
SOURCES_FILE="$(mktemp)"
trap 'rm -f "$SOURCES_FILE"' EXIT
find src -type f -name '*.java' | sort > "$SOURCES_FILE"

if [[ ! -s "$SOURCES_FILE" ]]; then
    echo "[ERROR] Tidak ada file .java ditemukan di folder src/." >&2
    exit 1
fi

echo "==> Mengompilasi $(wc -l < "$SOURCES_FILE") file sumber Java ke bin/..."
"$JAVAC_BIN" "${RELEASE_ARGS[@]}" -encoding UTF-8 -d bin @"$SOURCES_FILE"

# 4. Buat Executable JAR
JAR_PATH="dist/${APP_NAME}.jar"
echo "==> Membuat Executable JAR di ${JAR_PATH}..."
"$JAR_BIN" cfe "$JAR_PATH" "$MAIN_CLASS" -C bin .

# 5. Siapkan folder staging rilis
STAGE_NAME="${APP_NAME}-${VERSION}"
STAGE_DIR="dist/${STAGE_NAME}"
echo "==> Menyiapkan folder staging di ${STAGE_DIR}/..."
mkdir -p "${STAGE_DIR}/data"

cp "$JAR_PATH" "${STAGE_DIR}/${APP_NAME}.jar"
if [[ -f "data/inventory.csv" ]]; then
    cp "data/inventory.csv" "${STAGE_DIR}/data/inventory.csv"
fi

# 5a. Skrip peluncur Windows (CRLF line endings)
cat << 'EOF' | sed 's/$/\r/' > "${STAGE_DIR}/run-windows.bat"
@echo off
setlocal
cd /d "%~dp0"

where javaw >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    where java >nul 2>nul
    if %ERRORLEVEL% NEQ 0 (
        echo ================================================================
        echo  Java JDK/JRE tidak ditemukan di komputer ini.
        echo  Silakan pasang Java 17 atau lebih baru terlebih dahulu
        echo  (contoh: Eclipse Temurin / Oracle JDK), lalu coba lagi.
        echo  Unduh Java: https://adoptium.net/
        echo ================================================================
        pause
        exit /b 1
    )
    start "" java -jar "%~dp0MiniInventoryManager.jar" %*
    exit /b 0
)

start "" javaw -jar "%~dp0MiniInventoryManager.jar" %*
exit /b 0
EOF

# 5b. Skrip peluncur Linux / macOS
cat << 'EOF' > "${STAGE_DIR}/run-linux-mac.sh"
#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if ! command -v java >/dev/null 2>&1; then
    echo "================================================================"
    echo " Java (JRE/JDK) belum terpasang atau tidak ditemukan di PATH."
    echo " Silakan pasang Java 17 atau lebih baru terlebih dahulu."
    echo " Unduh Java: https://adoptium.net/"
    echo "================================================================"
    exit 1
fi

exec java -jar MiniInventoryManager.jar "$@"
EOF
chmod +x "${STAGE_DIR}/run-linux-mac.sh"

# 5c. Panduan singkat berbahasa Indonesia
cat << EOF > "${STAGE_DIR}/CARA-MENJALANKAN.txt"
======================================================================
  MINI INVENTORY MANAGER (${VERSION}) — PANDUAN MENJALANKAN APLIKASI
======================================================================

1. PRASYARAT
   - Komputer harus memiliki Java Runtime (JRE) atau Java JDK versi 17
     atau lebih baru.
   - Cek dengan perintah terminal/CMD:
       java -version
   - Jika belum terpasang, unduh Java gratis di: https://adoptium.net/

2. CARA MENJALANKAN DI WINDOWS
   - Klik ganda (double-click) file: run-windows.bat
   - Atau jalankan lewat Command Prompt / PowerShell di folder ini:
       java -jar MiniInventoryManager.jar

3. CARA MENJALANKAN DI LINUX / macOS
   - Jalankan lewat Terminal di folder ini:
       ./run-linux-mac.sh
     (Jika belum executable: chmod +x run-linux-mac.sh)
   - Atau jalankan langsung:
       java -jar MiniInventoryManager.jar

4. PENYIMPANAN DATA CSV
   - Data inventaris tersimpan otomatis pada folder:
       data/inventory.csv
     di sebelah file MiniInventoryManager.jar.
   - Jika folder data/ atau inventory.csv belum ada (misal Anda hanya
     mengunduh file .jar saja), aplikasi akan otomatis membuatnya
     berisi 32 data barang bawaan saat pertama kali dibuka.

5. PENYESUAIAN SKALA LAYAR HiDPI (OPSIONAL)
   - Aplikasi sudah memiliki Adaptive HiDPI Scaling otomatis.
   - Jika layar Anda beresolusi sangat tinggi (misal 2K/4K) dan ingin
     memperbesar atau memperkecil tampilan secara manual, jalankan
     dengan parameter -Dapp.uiScale (rentang 0.8 sampai 2.5):
       java -Dapp.uiScale=1.25 -jar MiniInventoryManager.jar
======================================================================
EOF

# 6. Kemas folder staging menjadi arsip ZIP
ZIP_NAME="${STAGE_NAME}.zip"
ZIP_PATH="dist/${ZIP_NAME}"
echo "==> Mengemas arsip ZIP di ${ZIP_PATH}..."

if command -v zip >/dev/null 2>&1; then
    (cd dist && zip -rq "$ZIP_NAME" "$STAGE_NAME")
elif command -v python3 >/dev/null 2>&1; then
    (cd dist && python3 -m zipfile -c "$ZIP_NAME" "$STAGE_NAME")
else
    (cd dist && "$JAR_BIN" cMf "$ZIP_NAME" "$STAGE_NAME")
fi

# 7. Tampilkan ringkasan artefak final
echo ""
echo "======================================================================"
echo " BUILD RILIS SELESAI (${VERSION})"
echo " File siap diunggah ke GitHub Releases:"
echo "   1. ${PROJECT_ROOT}/${JAR_PATH}"
echo "   2. ${PROJECT_ROOT}/${ZIP_PATH}"
echo "======================================================================"
ls -lh "$JAR_PATH" "$ZIP_PATH"
