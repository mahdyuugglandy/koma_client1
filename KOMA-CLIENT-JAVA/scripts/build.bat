@echo off
setlocal EnableExtensions EnableDelayedExpansion

cd /d "%~dp0\.."
echo ============================================
echo  KOMA CLIENT 4.0 - Forge 1.8.9 Build Script
echo ============================================

set "FOUND_JDK8="

rem 1. Check current JAVA_HOME
if defined JAVA_HOME (
  if exist "%JAVA_HOME%\bin\javac.exe" (
    "%JAVA_HOME%\bin\java.exe" -version 2>&1 | findstr /C:"1.8." >nul
    if not errorlevel 1 set "FOUND_JDK8=%JAVA_HOME%"
  )
)

rem 2. Auto-detect JDK 8 in standard Windows locations (even if Java 17 is default)
if not defined FOUND_JDK8 (
  for %%R in (
    "C:\Program Files\Eclipse Adoptium"
    "C:\Program Files\Java"
    "C:\Program Files\AdoptOpenJDK"
    "C:\Program Files\Zulu"
    "C:\Program Files\Amazon Corretto"
    "C:\Program Files\BellSoft"
    "%USERPROFILE%\.jdks"
  ) do (
    if exist "%%~R" (
      for /d %%D in ("%%~R\*") do (
        if not defined FOUND_JDK8 (
          if exist "%%~D\bin\javac.exe" (
            "%%~D\bin\java.exe" -version 2>&1 | findstr /C:"1.8." >nul
            if not errorlevel 1 set "FOUND_JDK8=%%~D"
          )
        )
      )
    )
  )
)

if not defined FOUND_JDK8 (
  echo.
  echo ERROR: JDK 8 (Java 1.8) was not found!
  echo ForgeGradle 2.1 for Minecraft 1.8.9 requires Java 8 (Java 17 will NOT work).
  echo.
  echo Install Eclipse Temurin JDK 8 (Windows x64) from:
  echo   https://adoptium.net/temurin/releases/?version=8
  echo.
  echo Then re-run scripts\build.bat.
  pause
  exit /b 1
)

echo Using JDK 8: %FOUND_JDK8%
set "JAVA_HOME=%FOUND_JDK8%"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo.
echo [1/2] Setting up Forge 1.8.9 workspace and compiling KOMA CLIENT 4.0...
call gradlew.bat setupDecompWorkspace build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Scroll up to review the Gradle output.
  pause
  exit /b 1
)

echo.
echo ============================================
echo  BUILD COMPLETE!
echo  JAR: build\libs\koma-client-1.8.9-4.0.0.jar
echo ============================================
echo.
echo Copy the JAR to %%APPDATA%%\.minecraft\mods\
pause
endlocal
