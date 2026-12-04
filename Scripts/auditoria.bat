@echo off
REM Auditoria de seguranca reproduzivel (Windows). Uso: Scripts\auditoria.bat [--owasp]
cd /d "%~dp0.."
if not exist target\auditoria mkdir target\auditoria
echo == 1. Testes de seguranca e autorizacao ==
call mvn -q test -Djacoco.skip=true -Dtest=AuditoriaSegurancaTest,CaixaPretaTest,ServicosIntegrationTest,RoteiroProfessorE2ETest,RepositoriosIntegrationTest > target\auditoria\testes-seguranca.log 2>&1
if errorlevel 1 (echo Testes: FALHOU - ver target\auditoria\testes-seguranca.log) else (echo Testes: OK)
echo == 2. Dependencias (OSV) ==
call mvn -q -Dstyle.color=never dependency:list -DoutputFile=target\dependencias.txt -DincludeScope=test >nul 2>&1
where python >nul 2>&1 && python Scripts\verificar-dependencias.py target\auditoria\dependencias-osv.md
where python >nul 2>&1 || echo Python nao encontrado: rode com --owasp para usar o OWASP Dependency-Check
if "%1"=="--owasp" (
  echo == 3. OWASP Dependency-Check ==
  call mvn -Pseguranca -DskipTests verify
)
echo Resultados em target\auditoria\
