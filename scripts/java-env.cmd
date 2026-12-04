@echo off
rem Procura um JDK nas configuracoes e pastas locais.
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" goto found
for /d %%J in ("%ProgramFiles%\Java\jdk-2*" "%ProgramFiles%\Microsoft\jdk-2*" "%ProgramFiles%\Eclipse Adoptium\jdk-2*" "%USERPROFILE%\.jdks\*21*") do if exist "%%~fJ\bin\javac.exe" set "JAVA_HOME=%%~fJ"
if not defined JAVA_HOME goto missing
if not exist "%JAVA_HOME%\bin\javac.exe" goto missing
:found
echo Java: %JAVA_HOME%
exit /b 0
:missing
echo Instale um JDK 21 ou superior e configure JAVA_HOME para a pasta do JDK.
exit /b 1
