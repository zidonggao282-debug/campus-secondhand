@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo    二手交易平台 - 一键打包脚本
echo ========================================
echo.

set PROJECT_DIR=%~dp0
set OUTPUT_DIR=%PROJECT_DIR%dist-package
set BACKEND_SRC=%PROJECT_DIR%src\main\resources
set TEMP_STATIC=%PROJECT_DIR%temp-static

echo [1/6] 清理旧构建...
if exist "%OUTPUT_DIR%" rmdir /s /q "%OUTPUT_DIR%"
if exist "%TEMP_STATIC%" rmdir /s /q "%TEMP_STATIC%"
mkdir "%OUTPUT_DIR%"
mkdir "%TEMP_STATIC%"
echo      完成
echo.

echo [2/6] 构建前端...
cd /d "%PROJECT_DIR%vue"
call npm run build
if errorlevel 1 (
    echo      前端构建失败！
    pause
    exit /b 1
)
echo      前端构建完成
echo.

echo [3/6] 嵌入前端到后端资源目录...
:: 备份原static目录（如果存在）
if exist "%BACKEND_SRC%\static" move "%BACKEND_SRC%\static" "%TEMP_STATIC%-backup" >nul
:: 复制前端构建结果到static目录
xcopy /e /y "%PROJECT_DIR%vue\dist" "%BACKEND_SRC%\static\" >nul
echo      前端已嵌入后端
echo.

echo [4/6] 构建后端...
cd /d "%PROJECT_DIR%"
call mvn clean package -DskipTests
if errorlevel 1 (
    echo      后端构建失败！
    :: 恢复备份
    if exist "%TEMP_STATIC%-backup" (
        rmdir /s /q "%BACKEND_SRC%\static"
        move "%TEMP_STATIC%-backup" "%BACKEND_SRC%\static" >nul
    )
    pause
    exit /b 1
)
echo      后端构建完成
echo.

echo [5/6] 恢复后端资源目录...
:: 删除嵌入的static目录，恢复原状
if exist "%BACKEND_SRC%\static" rmdir /s /q "%BACKEND_SRC%\static"
if exist "%TEMP_STATIC%-backup" move "%TEMP_STATIC%-backup" "%BACKEND_SRC%\static" >nul
if exist "%TEMP_STATIC%" rmdir /s /q "%TEMP_STATIC%"
echo      资源目录已恢复
echo.

echo [6/6] 整理输出文件...
mkdir "%OUTPUT_DIR%"

copy /y "%PROJECT_DIR%target\springboot-0.0.1-SNAPSHOT.jar" "%OUTPUT_DIR%\" >nul
copy /y "%PROJECT_DIR%sql\pro_secondhand.sql" "%OUTPUT_DIR%\" >nul

:: 复制必要的文件
xcopy /e /y "%PROJECT_DIR%files" "%OUTPUT_DIR%files\" >nul 2>nul

echo      文件整理完成
echo.

:: 生成启动说明
(
echo ========================================
echo    二手交易平台 - 启动说明
echo ========================================
echo.
echo 【准备工作】
echo   1. 安装 MySQL 8.0+
echo   2. 创建数据库: create database pro_secondhand;
echo   3. 导入数据: mysql -u root -p pro_secondhand ^< pro_secondhand.sql
echo   4. 修改数据库密码（如需要）:
echo      用记事本打开 jar 文件修改 application.yaml
echo      或重新编译后端
echo.
echo 【启动系统】
echo   双击运行: start.bat
echo   或命令行: java -jar springboot-0.0.1-SNAPSHOT.jar
echo.
echo 【访问系统】
echo   浏览器访问: http://localhost:9090
echo.
echo 【账号】
echo   管理员: admin / 123456
echo   用户: user1 / 123456
echo.
echo ========================================
) > "%OUTPUT_DIR%\启动说明.txt"

:: 创建启动脚本
(
echo @echo off
echo chcp 65001 ^>nul
echo title 二手交易平台
echo echo 正在启动二手交易平台...
echo java -jar springboot-0.0.1-SNAPSHOT.jar
echo pause
) > "%OUTPUT_DIR%\start.bat"

echo.
echo ========================================
echo    打包完成！
echo ========================================
echo.
echo 输出目录: %OUTPUT_DIR%
echo.
echo 包含文件:
echo   - springboot-0.0.1-SNAPSHOT.jar  (后端服务)
echo   - pro_secondhand.sql            (数据库脚本)
echo   - files\                         (上传的文件)
echo   - start.bat                     (启动脚本)
echo   - 启动说明.txt
echo.
echo 使用方法:
echo   1. 导入数据库脚本到MySQL
echo   2. 双击 start.bat 启动
echo   3. 浏览器访问 http://localhost:9090
echo.
pause
