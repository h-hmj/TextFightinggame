@echo off
chcp 65001 >nul
echo ==========================================
echo      文字格斗游戏 - 启动器
echo ==========================================
echo.

REM 检查Java版本
echo 正在检查Java版本...
java -version
echo.

REM 检查MySQL服务是否启动
echo 正在检查MySQL服务...
sc query MySQL >nul 2>nul
if %errorlevel% equ 0 (
    echo MySQL服务已启动
) else (
    echo 警告：MySQL服务未启动，请先启动MySQL服务
    echo 按任意键继续...
    pause >nul
)
echo.

REM 使用Maven编译项目
echo 正在编译项目...
mvn clean compile
echo.

REM 运行游戏
echo 正在启动游戏...
echo ==========================================
echo. 
mvn exec:java -Dexec.mainClass="App"

pause
