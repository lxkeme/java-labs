@echo off
rem Сборка и запуск игры. Нужен JDK 17+.
cd /d "%~dp0"
chcp 65001 > nul

set "JDK=%USERPROFILE%\.jdks\openjdk-25"
if not exist "%JDK%\bin\javac.exe" set "JDK=%JAVA_HOME%"

if not exist out mkdir out
"%JDK%\bin\javac.exe" -encoding UTF-8 -d out src\scotlandyard\*.java src\scotlandyard\model\*.java src\scotlandyard\ui\*.java
if errorlevel 1 (
    echo Ошибка компиляции
    pause
    exit /b 1
)

"%JDK%\bin\java.exe" -cp out scotlandyard.Main
