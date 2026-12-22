@echo off
rem Usage: run_demo.bat N   (N = 1..20)
rem 17: temporarily sets SmsChannel.MIN_LENGTH = 12, runs, then restores 11
setlocal
cd /d "%~dp0"
set DIR=demo\ru\edu\pr12
if "%~1"=="" (
  echo Usage: run_demo.bat N   where N = 1..20
  dir /b %DIR%
  exit /b 1
)
set N=%~1
if "%N:~1%"=="" set N=0%N%
set CLS=
for %%f in (%DIR%\Demo%N%_*.java) do set CLS=%%~nf
if "%CLS%"=="" (
  echo Demo %N% not found in %DIR%
  exit /b 1
)
if "%N%"=="17" goto minlength
call :build || exit /b 1
java -cp out ru.edu.pr12.%CLS%
exit /b

:minlength
set SRC=src\ru\edu\pr12\SmsChannel.java
echo ===== BEFORE: MIN_LENGTH = 11 =====
call :build || exit /b 1
java -cp out ru.edu.pr12.%CLS%
powershell -NoProfile -Command "$p=(Resolve-Path '%SRC%').Path; $t=[IO.File]::ReadAllText($p); [IO.File]::WriteAllText($p, $t.Replace('MIN_LENGTH = 11;', 'MIN_LENGTH = 12;'))"
echo.
echo ===== AFTER: MIN_LENGTH = 12 =====
findstr /c:"MIN_LENGTH = 12" "%SRC%"
call :build
java -cp out ru.edu.pr12.%CLS%
echo.
echo SelfCheck with old expectations (check "+7999000000" must now be updated):
java -cp out ru.edu.pr12.SelfCheck | findstr /b /c:"Unit:" /c:"FAIL"
powershell -NoProfile -Command "$p=(Resolve-Path '%SRC%').Path; $t=[IO.File]::ReadAllText($p); [IO.File]::WriteAllText($p, $t.Replace('MIN_LENGTH = 12;', 'MIN_LENGTH = 11;'))"
echo.
echo ===== RESTORED: =====
findstr /c:"MIN_LENGTH = 11" "%SRC%"
exit /b

:build
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do echo %%f>>sources.txt
echo %DIR%\%CLS%.java>>sources.txt
javac -encoding UTF-8 -d out @sources.txt
set ERR=%ERRORLEVEL%
del sources.txt
exit /b %ERR%
