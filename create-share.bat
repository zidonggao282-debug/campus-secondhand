@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo    二手交易平台 - 清理并打包分享
echo ========================================
echo.

set PROJECT_DIR=%~dp0
set SHARE_DIR=%PROJECT_DIR%分享版-二手交易平台

echo [1/4] 清理构建缓存...
if exist "%SHARE_DIR%" rmdir /s /q "%SHARE_DIR%"
mkdir "%SHARE_DIR%"
echo      完成
echo.

echo [2/4] 复制项目文件...
:: 复制源码
xcopy /e /y "%PROJECT_DIR%src" "%SHARE_DIR%src\" >nul
xcopy /e /y "%PROJECT_DIR%vue\src" "%SHARE_DIR%vue\src\" >nul
xcopy /e /y "%PROJECT_DIR%vue\public" "%SHARE_DIR%vue\public\" >nul 2>nul
xcopy /e /y "%PROJECT_DIR%vue\index.html" "%SHARE_DIR%vue\" >nul
xcopy /e /y "%PROJECT_DIR%vue\vite.config.js" "%SHARE_DIR%vue\" >nul
xcopy /e /y "%PROJECT_DIR%vue\package.json" "%SHARE_DIR%vue\" >nul
xcopy /e /y "%PROJECT_DIR%vue\jsconfig.json" "%SHARE_DIR%vue\" >nul
xcopy /e /y "%PROJECT_DIR%vue\config" "%SHARE_DIR%vue\config\" >nul 2>nul

:: 复制后端配置
copy /y "%PROJECT_DIR%pom.xml" "%SHARE_DIR%\" >nul

:: 复制SQL和启动脚本
xcopy /e /y "%PROJECT_DIR%sql" "%SHARE_DIR%sql\" >nul
copy /y "%PROJECT_DIR%start-backend.bat" "%SHARE_DIR%\" >nul

:: 复制说明文档
copy /y "%PROJECT_DIR%README-VSCode启动指南.md" "%SHARE_DIR%\" >nul
copy /y "%PROJECT_DIR%项目启动说明.md" "%SHARE_DIR%\" >nul

echo      文件复制完成
echo.

echo [3/4] 创建必要目录...
mkdir "%SHARE_DIR%vue\node_modules" 2>nul
mkdir "%SHARE_DIR%files" 2>nul
echo      目录创建完成
echo.

echo [4/4] 生成安装说明...
(
echo ========================================
echo    二手交易平台 - 安装启动指南
echo ========================================
echo.
echo 【环境要求】
echo   - Node.js 18+
echo   - Maven 3.8+
echo   - MySQL 8.0+
echo   - JDK 17
echo.
echo 【快速启动】
echo.
echo 一、后端启动：
echo   1. 安装Maven依赖: mvn clean install
echo   2. 导入数据库: sql\pro_secondhand.sql
echo   3. 修改配置: src\main\resources\application.yaml (数据库密码)
echo   4. 启动后端: start-backend.bat
echo.
echo 二、前端启动：
echo   1. 安装依赖: cd vue ^&^& npm install
echo   2. 启动前端: cd vue ^&^& npm run dev
echo.
echo 三、访问系统
echo   http://localhost:9090 (后端端口)
echo   http://localhost:5173 (前端开发端口)
echo.
echo 四、账号
echo   管理员: admin / 123456
echo   用户: user1 / 123456
echo.
echo ========================================
) > "%SHARE_DIR%\安装启动指南.txt"

echo      说明文件生成完成
echo.

echo ========================================
echo    清理完成！
echo ========================================
echo.
echo 分享目录: %SHARE_DIR%
echo.
echo 下一步:
echo   1. 将 "分享版-二手交易平台" 文件夹压缩成ZIP
echo   2. 把ZIP发给别人即可
echo.
pause
