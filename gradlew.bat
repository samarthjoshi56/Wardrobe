@echo off
setlocal
set VERSION=8.11.1
set DIST=%USERPROFILE%\.gradle\wardrobe-gradle\gradle-%VERSION%
if not exist "%DIST%\bin\gradle.bat" (
 if not exist "%USERPROFILE%\.gradle\wardrobe-gradle" mkdir "%USERPROFILE%\.gradle\wardrobe-gradle"
 powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip'; $z='%USERPROFILE%\.gradle\wardrobe-gradle\gradle-%VERSION%-bin.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive -Force $z '%USERPROFILE%\.gradle\wardrobe-gradle'"
)
call "%DIST%\bin\gradle.bat" -p "%~dp0" %*
