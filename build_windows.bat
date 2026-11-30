@echo off
cd /d "%~dp0"
echo === Dang bien dich Xianxia Cultivation: Immortal Sword Art (MC 26.3) ===
where gradle >nul 2>nul
if %errorlevel% neq 0 (
    echo [LOI] Chua cai Gradle hoac Java 25. Hay cai Java 25 va Gradle roi chay lai file nay.
    pause
    exit /b 1
)
call gradle build --no-daemon
if %errorlevel% neq 0 (
    echo [LOI] Qua trinh build that bai. Kiem tra ket noi mang hoac phien ban Java 25.
    pause
    exit /b 1
)
copy /Y build\libs\immortal-sword-art-1.0.0.jar "%USERPROFILE%\Desktop\"
echo === THANH CONG! File immortal-sword-art-1.0.0.jar da duoc luu ra Desktop ===
pause
