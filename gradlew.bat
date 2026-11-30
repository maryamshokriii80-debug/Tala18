@echo off
set GRADLE_VERSION=8.9
set GRADLE_DIR=%USERPROFILE%\.gradle\wrapper\dists\gradle-%GRADLE_VERSION%-bin\tala18
set GRADLE_BIN=%GRADLE_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat
if not exist "%GRADLE_BIN%" (
  if not exist "%GRADLE_DIR%" mkdir "%GRADLE_DIR%"
  powershell -Command "Invoke-WebRequest https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip -OutFile '%GRADLE_DIR%\gradle.zip'"
  powershell -Command "Expand-Archive -Force '%GRADLE_DIR%\gradle.zip' '%GRADLE_DIR%'"
)
call "%GRADLE_BIN%" %*
