@echo off
REM Builds PeerBridge and installs it on the connected phone / running emulator (Windows).
cd /d "%~dp0"

if "%ANDROID_HOME%"=="" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not exist "%ANDROID_HOME%" (
  echo Android SDK not found. Open the project once in Android Studio, or set ANDROID_HOME.
  exit /b 1
)
set "SDK_ESCAPED=%ANDROID_HOME:\=\\%"
> local.properties echo sdk.dir=%SDK_ESCAPED%

if "%JAVA_HOME%"=="" if exist "C:\Program Files\Android\Android Studio\jbr" set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"

call gradlew.bat installDebug || exit /b 1
"%ANDROID_HOME%\platform-tools\adb.exe" shell am start -n com.peerbridge.app/.ui.WelcomeActivity
