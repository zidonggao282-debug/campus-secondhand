@echo off
chcp 65001
echo ==========================================
echo      二手交易平台启动脚本
echo ==========================================
echo.

echo [1/2] 正在启动后端服务...
cd /d "d:\OneDrive\桌面\毕设\源码-二手交易平台(3+3)"
start "后端服务" cmd /k "java -jar target\springboot-0.0.1-SNAPSHOT.jar"

echo [2/2] 正在启动前端服务...
cd /d "d:\OneDrive\桌面\毕设\源码-二手交易平台(3+3)\vue"
start "前端服务" cmd /k "npm run dev"

echo.
echo ==========================================
echo  项目启动信息：
echo ==========================================
echo  前端地址: http://localhost:5173
echo  后端地址: http://localhost:9090
echo ==========================================
echo.
echo 项目启动中，请稍候...
echo.
pause
