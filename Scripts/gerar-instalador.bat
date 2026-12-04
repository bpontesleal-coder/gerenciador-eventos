@echo off
REM ============================================================
REM  Gera o INSTALADOR do Gerenciador de Eventos para Windows
REM  Requisitos: JDK 17+ (com jpackage) e Maven no PATH.
REM  Para gerar .exe/.msi o jpackage precisa do WiX Toolset:
REM    - JDK 17 a 23: WiX 3.14  (https://github.com/wixtoolset/wix3/releases)
REM    - JDK 24 ou mais novo: WiX 3.14, 4 ou 5
REM  Sem WiX, o script gera uma versao portatil (pasta + .zip) que tambem funciona.
REM  Uso: Scripts\gerar-instalador.bat   (rodar na pasta do projeto)
REM ============================================================
setlocal
cd /d "%~dp0.."

echo [1/3] Compilando e empacotando com Maven...
call mvn -q -DskipTests package
if errorlevel 1 goto erro

echo [2/3] Preparando arquivos...
if exist target\instalador rmdir /s /q target\instalador
mkdir target\instalador\entrada
copy /y target\gerenciador-eventos.jar target\instalador\entrada\ >nul

echo [3/3] Gerando instalador .exe com jpackage...
jpackage --type exe ^
  --name "GerenciadorEventos" ^
  --app-version 1.0.0 ^
  --vendor "PRJ - Projeto de Sistemas" ^
  --description "Gerenciador de Eventos" ^
  --input target\instalador\entrada ^
  --main-jar gerenciador-eventos.jar ^
  --main-class br.edu.prj.eventos.App ^
  --icon Src\main\resources\icons\app-icon.ico ^
  --win-menu --win-shortcut --win-dir-chooser --win-per-user-install ^
  --win-menu-group "Gerenciador de Eventos" ^
  --dest target\instalador
if errorlevel 1 goto portatil

echo.
echo Instalador gerado em target\instalador\GerenciadorEventos-1.0.0.exe
goto fim

:portatil
echo.
echo WiX nao encontrado (ou falhou). Gerando versao portatil (app-image)...
jpackage --type app-image ^
  --name "GerenciadorEventos" ^
  --app-version 1.0.0 ^
  --input target\instalador\entrada ^
  --main-jar gerenciador-eventos.jar ^
  --main-class br.edu.prj.eventos.App ^
  --icon Src\main\resources\icons\app-icon.ico ^
  --dest target\instalador
if errorlevel 1 goto erro
powershell -NoProfile -Command "Compress-Archive -Force -Path target\instalador\GerenciadorEventos -DestinationPath target\instalador\GerenciadorEventos-portatil.zip"
echo Versao portatil: target\instalador\GerenciadorEventos\GerenciadorEventos.exe
echo Zip para distribuir: target\instalador\GerenciadorEventos-portatil.zip
goto fim

:erro
echo ERRO ao gerar o instalador.
exit /b 1

:fim
endlocal
