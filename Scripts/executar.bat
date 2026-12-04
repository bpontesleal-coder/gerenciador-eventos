@echo off
REM Compila (sem testes) e executa o Gerenciador de Eventos.
cd /d "%~dp0.."
call mvn -q -DskipTests package || exit /b 1
java -jar target\gerenciador-eventos.jar
