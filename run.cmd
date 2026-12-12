@echo off
setlocal
cd /d "%~dp0"
set "MVN=mvn.cmd"
if exist "D:\maven\apache-maven-3.9.16\bin\mvn.cmd" set "MVN=D:\maven\apache-maven-3.9.16\bin\mvn.cmd"
set "APP="
for /d %%D in (0*-*) do echo %%D
set "CHOICE=%~1"
if not defined CHOICE set /p "CHOICE=Chon vi du (1-3): "
for /d %%D in (0*-*) do for /f "tokens=1 delims=-" %%I in ("%%D") do if "%%I"=="0%CHOICE%" set "APP=%%D"
if not defined APP exit /b 1
cd /d "%APP%"
set "PROFILE="
if /i "%~2"=="manual" set "PROFILE=-Pmanual"
if /i "%~3"=="manual" set "PROFILE=-Pmanual"
if /i "%~2"=="custom" set "APP_CUSTOM_LOGIN=true"
call "%MVN%" %PROFILE% clean spring-boot:run
exit /b %errorlevel%
