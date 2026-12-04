@echo off
setlocal
cd /d "%~dp0"
call scripts\java-env.cmd
if errorlevel 1 exit /b 1
rem Instala as dependencias e compila a interface.
pushd frontend
call npm.cmd ci --no-audit --no-fund
if errorlevel 1 goto frontendFailed
call npm.cmd run build
if errorlevel 1 goto frontendFailed
popd
rem Copia a interface e valida o backend Java.
node scripts\sync-frontend.mjs
if errorlevel 1 exit /b 1
call mvnw.cmd -B -ntp verify
if errorlevel 1 exit /b 1
echo Compilacao concluida: target\estoque-maria-claro-java.jar
exit /b 0
:frontendFailed
popd
exit /b 1
