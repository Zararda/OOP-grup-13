@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
if not exist out mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
  set "p=%%f"
  echo "!p:\=/!">>sources.txt
)
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (echo Derleme HATALI) else (echo Derleme tamam)
