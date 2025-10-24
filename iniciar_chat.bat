@echo off
setlocal ENABLEEXTENSIONS

REM === Rutas base ===
set "ROOT=%~dp0"
set "SERVER_DIR=%ROOT%psp-chat-server\target"
set "CLIENT_DIR=%ROOT%psp-chat-client\target"

REM === Detectar JARs automáticamente ===
set "SERVER_JAR="
for %%F in ("%SERVER_DIR%\psp-chat-server-*.jar") do ( set "SERVER_JAR=%%~fF" & goto :foundServer )
:foundServer

set "CLIENT_JAR="
for %%F in ("%CLIENT_DIR%\psp-chat-client-*.jar") do ( set "CLIENT_JAR=%%~fF" & goto :foundClient )
:foundClient

REM === Validaciones ===
if "%SERVER_JAR%"=="" (
  echo [ERROR] No se encontro el JAR del servidor en "%SERVER_DIR%".
  echo Ejecuta "Clean and Build" en psp-chat-server.
  exit /b 1
)
if "%CLIENT_JAR%"=="" (
  echo [ERROR] No se encontro el JAR del cliente en "%CLIENT_DIR%".
  echo Ejecuta "Clean and Build" en psp-chat-client.
  exit /b 1
)

REM === Puerto opcional (por defecto 5050) ===
set "PORT=%~1"
if "%PORT%"=="" set "PORT=5050"

REM === Lanzar servidor SIN consola (javaw) y que la ventana se cierre ===
start "" javaw -jar "%SERVER_JAR%" %PORT%

REM === Espera breve y silenciosa (2 s) ===
ping -n 2 127.0.0.1 >nul

REM === Lanzar cliente SIN consola (javaw) ===
start "" javaw -jar "%CLIENT_JAR%"

endlocal
exit /b 0


