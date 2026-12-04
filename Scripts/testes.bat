@echo off
REM Roda TODOS os testes (unitarios, integracao, caixa-preta, E2E, seguranca) e gera a cobertura JaCoCo.
REM Os testes E2E de interface abrem janelas rapidamente: nao mexa no mouse/teclado enquanto rodam.
cd /d "%~dp0.."
call mvn clean verify
if errorlevel 1 (
  echo.
  echo HOUVE FALHAS. Veja target\surefire-reports\*.txt
  exit /b 1
)
echo.
echo Relatorio de testes:    target\surefire-reports\
echo Relatorio de cobertura: target\site\jacoco\index.html
