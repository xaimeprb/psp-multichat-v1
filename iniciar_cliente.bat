@echo off
setlocal ENABLEEXTENSIONS

REM === Raíz del monorepo (esta carpeta) ===
set "ROOT=%~dp0"

REM === Carpeta del target del cliente (Maven/NetBeans) ===
set "CLIENT_DIR=%ROOT%psp-chat-client\target"

REM === Buscar el JAR del cliente automáticamente (por nombre con versión) ===
set "CLIENT_JAR="
for %%F in ("%CLIENT_DIR%\psp-chat-client-*.jar") do (
  set "CLIENT_JAR=%%~fF"
  goto :foundClient
)
:foundClient

REM === Validar que existe ===
if "%CLIENT_JAR%"=="" (
  echo [ERROR] No se encontro el JAR del cliente en "%CLIENT_DIR%".
  echo         Ejecuta "Clean and Build" en el proyecto psp-chat-client.
  exit /b 1
)

REM === (Opcional) nº de instancias a abrir: 1 por defecto ===
set "INSTANCES=%~1"
if "%INSTANCES%"=="" set "INSTANCES=1"

REM === Lanzar N instancias SIN consola (javaw) ===
for /L %%I in (1,1,%INSTANCES%) do (
  start "" javaw -jar "%CLIENT_JAR%"
)

endlocal
exit /b 0
