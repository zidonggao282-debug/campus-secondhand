@echo off
chcp 65001
echo ==========================================
echo      二手交易平台后端启动脚本
echo ==========================================
echo.

cd /d "d:\OneDrive\桌面\毕设\源码-二手交易平台(3+3)\源码-二手交易平台(3+3)"

echo 正在编译并启动 Spring Boot 后端服务...
echo 请稍候...
echo.

:: 使用 Maven Wrapper 或本地 Maven 启动
if exist "mvnw.cmd" (
    call mvnw.cmd spring-boot:run -DskipTests
) else (
    call mvn spring-boot:run -DskipTests
)

pause
