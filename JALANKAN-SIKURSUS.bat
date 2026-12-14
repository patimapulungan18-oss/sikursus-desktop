@echo off
rem Letakkan file ini satu folder dengan pom.xml
cd /d "%~dp0"
set "JAR=target\sikursus-desktop-1.0-SNAPSHOT.jar"
if not exist "%JAR%" (
    echo File jar belum ada. Lakukan Clean and Build di NetBeans dulu.
    pause
    exit /b 1
)
set "JAVAW=C:\Program Files\Apache NetBeans\jdk\bin\javaw.exe"
if not exist "%JAVAW%" set "JAVAW=javaw"
start "" "%JAVAW%" -jar "%JAR%"
