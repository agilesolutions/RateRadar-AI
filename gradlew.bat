@echo off
setlocal
set GRADLE_VERSION=9.9.4
set DIST_NAME=gradle-%GRADLE_VERSION%-bin
if not defined GRADLE_USER_HOME set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set BASE=%GRADLE_USER_HOME%\rateradar-bootstrap
set INSTALL_DIR=%BASE%\%DIST_NAME%
set ZIP=%BASE%\%DIST_NAME%.zip
if not exist "%INSTALL_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat" (
  if not exist "%BASE%" mkdir "%BASE%"
  if not exist "%ZIP%" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/%DIST_NAME%.zip' -OutFile '%ZIP%'"
    if errorlevel 1 exit /b 1
  )
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '%ZIP%' -DestinationPath '%INSTALL_DIR%' -Force"
  if errorlevel 1 exit /b 1
)
call "%INSTALL_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat" %*
endlocal
