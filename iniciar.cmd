@echo off
setlocal
cd /d "%~dp0"
rem Localiza o JDK antes de compilar.
call scripts\java-env.cmd
if errorlevel 1 exit /b 1
set "APP_PROFILE=local"
set "APP_PORT=8080"
rem Escolhe o perfil e a porta informados no comando.
:arguments
if "%~1"=="" goto build
if /I "%~1"=="-Avaliacao" goto evaluation
if /I "%~1"=="-Port" goto port
echo Argumento desconhecido: %~1
exit /b 1
:evaluation
set "APP_PROFILE=avaliacao"
shift
goto arguments
:port
shift
if "%~1"=="" exit /b 1
set "APP_PORT=%~1"
shift
goto arguments
rem Compila e inicia o servidor com o perfil escolhido.
:build
call mvnw.cmd -B -ntp -DskipTests package
if errorlevel 1 exit /b 1
echo Sistema: http://localhost:%APP_PORT% - Perfil: %APP_PROFILE%
"%JAVA_HOME%\bin\java.exe" -jar target\estoque-maria-claro-java.jar "--spring.profiles.active=%APP_PROFILE%" "--server.port=%APP_PORT%"
exit /b %errorlevel%
