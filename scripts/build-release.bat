@echo off
setlocal EnableDelayedExpansion

REM ==============================================================================
REM Build Script Rilis — Mini Inventory Manager (Windows)
REM Penggunaan: scripts\build-release.bat [versi]
REM Contoh    : scripts\build-release.bat v1.0.0
REM ==============================================================================

set "VERSION=%~1"
if "%VERSION%"=="" set "VERSION=v1.0.0"

set "APP_NAME=MiniInventoryManager"
set "MAIN_CLASS=com.inventory.Main"

pushd "%~dp0.." >nul
set "PROJECT_ROOT=%CD%"

REM 1. Temukan alat JDK (javac & jar)
set "JAVAC_BIN="
set "JAR_BIN="

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC_BIN=%JAVA_HOME%\bin\javac.exe"
    if exist "%JAVA_HOME%\bin\jar.exe" set "JAR_BIN=%JAVA_HOME%\bin\jar.exe"
)

if not defined JAVAC_BIN (
    for /f "delims=" %%I in ('where javac 2^>nul') do if not defined JAVAC_BIN set "JAVAC_BIN=%%I"
)
if not defined JAR_BIN (
    for /f "delims=" %%I in ('where jar 2^>nul') do if not defined JAR_BIN set "JAR_BIN=%%I"
)

if not defined JAVAC_BIN (
    echo [ERROR] javac tidak ditemukan. Pastikan Java JDK sudah terpasang dan terdaftar di PATH / JAVA_HOME.
    popd >nul
    exit /b 1
)
if not defined JAR_BIN (
    echo [ERROR] jar tidak ditemukan. Pastikan Java JDK sudah terpasang dan terdaftar di PATH / JAVA_HOME.
    popd >nul
    exit /b 1
)

for /f "tokens=2" %%V in ('"%JAVAC_BIN%" -version 2^>^&1') do set "JDK_VER=%%V"
for /f "tokens=1 delims=." %%M in ("%JDK_VER%") do set "JDK_MAJOR=%%M"

set "RELEASE_ARGS="
if %JDK_MAJOR% GEQ 17 (
    set "RELEASE_ARGS=--release 17"
) else if %JDK_MAJOR% GEQ 11 (
    set "RELEASE_ARGS=--release %JDK_MAJOR%"
)

echo ==^> Membangun rilis %APP_NAME% %VERSION%
echo     JDK Compiler : javac %JDK_VER% (%JAVAC_BIN%)
if defined RELEASE_ARGS echo     Target Bytecode: %RELEASE_ARGS%

REM 2. Bersihkan folder output lama
echo ==^> Membersihkan folder bin\ dan dist\...
if exist "bin" rmdir /s /q "bin"
if exist "dist" rmdir /s /q "dist"
mkdir "bin"
mkdir "dist"

REM 3. Kompilasi seluruh file .java di src\
set "SOURCES_FILE=%TEMP%\mini-inventory-sources-%RANDOM%.txt"
if exist "%SOURCES_FILE%" del /f /q "%SOURCES_FILE%"
set "FILE_COUNT=0"
for /r "src" %%F in (*.java) do (
    echo "%%~F">> "%SOURCES_FILE%"
    set /a FILE_COUNT+=1
)

if %FILE_COUNT% EQU 0 (
    echo [ERROR] Tidak ada file .java ditemukan di folder src\.
    if exist "%SOURCES_FILE%" del /f /q "%SOURCES_FILE%"
    popd >nul
    exit /b 1
)

echo ==^> Mengompilasi %FILE_COUNT% file sumber Java ke bin\...
"%JAVAC_BIN%" %RELEASE_ARGS% -encoding UTF-8 -d "bin" @"%SOURCES_FILE%"
set "COMPILE_ERR=%ERRORLEVEL%"
if exist "%SOURCES_FILE%" del /f /q "%SOURCES_FILE%"
if %COMPILE_ERR% NEQ 0 (
    echo [ERROR] Kompilasi Java gagal.
    popd >nul
    exit /b %COMPILE_ERR%
)

REM 4. Buat Executable JAR
set "JAR_PATH=dist\%APP_NAME%.jar"
echo ==^> Membuat Executable JAR di %JAR_PATH%...
"%JAR_BIN%" cfe "%JAR_PATH%" %MAIN_CLASS% -C "bin" .
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Gagal membuat file JAR.
    popd >nul
    exit /b 1
)

REM 5. Siapkan folder staging rilis
set "STAGE_NAME=%APP_NAME%-%VERSION%"
set "STAGE_DIR=dist\%STAGE_NAME%"
echo ==^> Menyiapkan folder staging di %STAGE_DIR%\...
mkdir "%STAGE_DIR%\data"

copy /y "%JAR_PATH%" "%STAGE_DIR%\%APP_NAME%.jar" >nul
if exist "data\inventory.csv" (
    copy /y "data\inventory.csv" "%STAGE_DIR%\data\inventory.csv" >nul
)

REM 5a. Skrip peluncur Windows
(
echo @echo off
echo setlocal
echo cd /d "%%~dp0"
echo.
echo where javaw ^>nul 2^>nul
echo if %%ERRORLEVEL%% NEQ 0 ^(
echo     where java ^>nul 2^>nul
echo     if %%ERRORLEVEL%% NEQ 0 ^(
echo         echo ================================================================
echo         echo  Java JDK/JRE tidak ditemukan di komputer ini.
echo         echo  Silakan pasang Java 17 atau lebih baru terlebih dahulu
echo         echo  ^(contoh: Eclipse Temurin / Oracle JDK^), lalu coba lagi.
echo         echo  Unduh Java: https://adoptium.net/
echo         echo ================================================================
echo         pause
echo         exit /b 1
echo     ^)
echo     start "" java -jar "%%~dp0MiniInventoryManager.jar" %%*
echo     exit /b 0
echo ^)
echo.
echo start "" javaw -jar "%%~dp0MiniInventoryManager.jar" %%*
echo exit /b 0
) > "%STAGE_DIR%\run-windows.bat"

REM 5b. Skrip peluncur Linux / macOS
(
echo #!/usr/bin/env bash
echo set -euo pipefail
echo.
echo cd "$(dirname "$0")"
echo.
echo if ! command -v java ^>/dev/null 2^>^&1; then
echo     echo "================================================================"
echo     echo " Java (JRE/JDK) belum terpasang atau tidak ditemukan di PATH."
echo     echo " Silakan pasang Java 17 atau lebih baru terlebih dahulu."
echo     echo " Unduh Java: https://adoptium.net/"
echo     echo "================================================================"
echo     exit 1
echo fi
echo.
echo exec java -jar MiniInventoryManager.jar "$@"
) > "%STAGE_DIR%\run-linux-mac.sh"

REM 5c. Panduan singkat berbahasa Indonesia
(
echo ======================================================================
echo   MINI INVENTORY MANAGER ^(%VERSION%^) — PANDUAN MENJALANKAN APLIKASI
echo ======================================================================
echo.
echo 1. PRASYARAT
echo    - Komputer harus memiliki Java Runtime ^(JRE^) atau Java JDK versi 17
echo      atau lebih baru.
echo    - Cek dengan perintah terminal/CMD:
echo        java -version
echo    - Jika belum terpasang, unduh Java gratis di: https://adoptium.net/
echo.
echo 2. CARA MENJALANKAN DI WINDOWS
echo    - Klik ganda ^(double-click^) file: run-windows.bat
echo    - Atau jalankan lewat Command Prompt / PowerShell di folder ini:
echo        java -jar MiniInventoryManager.jar
echo.
echo 3. CARA MENJALANKAN DI LINUX / macOS
echo    - Jalankan lewat Terminal di folder ini:
echo        ./run-linux-mac.sh
echo      ^(Jika belum executable: chmod +x run-linux-mac.sh^)
echo    - Atau jalankan langsung:
echo        java -jar MiniInventoryManager.jar
echo.
echo 4. PENYIMPANAN DATA CSV
echo    - Data inventaris tersimpan otomatis pada folder:
echo        data/inventory.csv
echo      di sebelah file MiniInventoryManager.jar.
echo    - Jika folder data/ atau inventory.csv belum ada ^(misal Anda hanya
echo      mengunduh file .jar saja^), aplikasi akan otomatis membuatnya
echo      berisi 32 data barang bawaan saat pertama kali dibuka.
echo.
echo 5. PENYESUAIAN SKALA LAYAR HiDPI ^(OPSIONAL^)
echo    - Aplikasi sudah memiliki Adaptive HiDPI Scaling otomatis.
echo    - Jika layar Anda beresolusi sangat tinggi ^(misal 2K/4K^) dan ingin
echo      memperbesar atau memperkecil tampilan secara manual, jalankan
echo      dengan parameter -Dapp.uiScale ^(rentang 0.8 sampai 2.5^):
echo        java -Dapp.uiScale=1.25 -jar MiniInventoryManager.jar
echo ======================================================================
) > "%STAGE_DIR%\CARA-MENJALANKAN.txt"

REM 6. Kemas folder staging menjadi arsip ZIP
set "ZIP_NAME=%STAGE_NAME%.zip"
set "ZIP_PATH=dist\%ZIP_NAME%"
echo ==^> Mengemas arsip ZIP di %ZIP_PATH%...

where powershell >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    powershell -NoProfile -Command "Compress-Archive -Path '%STAGE_DIR%' -DestinationPath '%ZIP_PATH%' -Force"
) else (
    pushd "dist" >nul
    "%JAR_BIN%" cMf "%ZIP_NAME%" "%STAGE_NAME%"
    popd >nul
)

if not exist "%ZIP_PATH%" (
    echo [ERROR] Gagal membuat arsip ZIP di %ZIP_PATH%.
    popd >nul
    exit /b 1
)

REM 7. Tampilkan ringkasan artefak final
echo.
echo ======================================================================
echo  BUILD RILIS SELESAI ^(%VERSION%^)
echo  File siap diunggah ke GitHub Releases:
echo    1. %PROJECT_ROOT%\%JAR_PATH%
echo    2. %PROJECT_ROOT%\%ZIP_PATH%
echo ======================================================================

popd >nul
endlocal
exit /b 0
