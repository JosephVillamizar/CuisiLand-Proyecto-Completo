@echo off
REM Genera CuisiLand.exe a partir de web\CuisiLand.html. Doble clic para ejecutar.
REM Requiere Go 1.24 o superior instalado (https://go.dev/dl/).
cd /d "%~dp0"

where go >nul 2>nul
if errorlevel 1 (
  echo No se encontro Go. Instalalo desde https://go.dev/dl/ y vuelve a ejecutar este archivo.
  pause
  exit /b 1
)

if not exist "web\CuisiLand.html" (
  echo No se encontro web\CuisiLand.html. Copia tu CuisiLand.html actualizado dentro de la carpeta web.
  pause
  exit /b 1
)

echo [1/3] Instalando herramienta de recursos...
go install github.com/akavel/rsrc@latest
if errorlevel 1 goto error

echo [2/3] Preparando recursos de Windows...
if exist icono.ico (
  rsrc -manifest cuisiland.exe.manifest -ico icono.ico -o rsrc_windows_amd64.syso
) else (
  rsrc -manifest cuisiland.exe.manifest -o rsrc_windows_amd64.syso
)
if errorlevel 1 goto error

echo [3/3] Compilando CuisiLand.exe...
set GOOS=windows
set GOARCH=amd64
go build -trimpath -ldflags "-s -w -H=windowsgui" -o CuisiLand.exe .
if errorlevel 1 goto error

echo.
echo Listo: se genero CuisiLand.exe en esta carpeta.
pause
exit /b 0

:error
echo.
echo Hubo un error. Copia el mensaje de arriba y pidemelo para revisarlo.
pause
exit /b 1
