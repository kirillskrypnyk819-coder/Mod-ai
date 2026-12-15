@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

echo === Mod-ai: сборка друга ===

if exist "gradlew.bat" (
    set GRADLE=gradlew.bat
) else (
    where gradle >nul 2>nul
    if errorlevel 1 (
        echo Не найден ни gradlew.bat, ни gradle в PATH.
        echo Установите Gradle 9.6 или выполните один раз: gradle wrapper --gradle-version 9.6.0
        pause
        exit /b 1
    )
    set GRADLE=gradle
)

echo Нужен JDK 25 ^(JAVA_HOME^). Текущая версия Java:
java -version

echo.
echo --- Проверка логики
if not exist out mkdir out
javac -encoding UTF-8 -d out src\main\java\dev\modai\friend\logic\*.java src\test\java\dev\modai\friend\logic\LogicSelfTest.java
if errorlevel 1 goto fail
java -ea -cp out dev.modai.friend.logic.LogicSelfTest
if errorlevel 1 goto fail

echo.
echo --- Сборка мода
call %GRADLE% build --no-daemon
if errorlevel 1 goto fail

echo.
echo Готово. Файл мода в папке build\libs\
dir /b build\libs\*.jar
pause
exit /b 0

:fail
echo.
echo Сборка не удалась. Посмотрите ошибки выше.
pause
exit /b 1
