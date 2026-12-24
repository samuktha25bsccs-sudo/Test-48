@echo off
setlocal
set DIR=%~dp0
set GRADLE_HOME=C:\Users\samuktha\ArtiRoti-tools\gradle\gradle-8.7
set JAVA_HOME=C:\Users\samuktha\ArtiRoti-tools\jdk17\jdk-17.0.14+7
set PATH=%JAVA_HOME%\bin;%GRADLE_HOME%\bin;%PATH%
call "%GRADLE_HOME%\bin\gradle.bat" %*
