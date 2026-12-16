@echo off
rem Сборка и запуск демонстрации. Нужен JDK 17+.
cd /d "%~dp0"
chcp 65001 > nul

rem Ищем JDK: сначала папка, куда IDEA скачивает JDK, потом JAVA_HOME
set "JDK=%USERPROFILE%\.jdks\openjdk-25"
if not exist "%JDK%\bin\javac.exe" set "JDK=%JAVA_HOME%"

if not exist out mkdir out
"%JDK%\bin\javac.exe" -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
    echo Ошибка компиляции
    pause
    exit /b 1
)

"%JDK%\bin\java.exe" -Dstdout.encoding=UTF-8 -cp out Main
pause
