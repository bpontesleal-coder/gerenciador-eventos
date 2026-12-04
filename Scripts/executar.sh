#!/usr/bin/env bash
# Compila (sem testes) e executa o Gerenciador de Eventos.
set -e
cd "$(dirname "$0")/.."
mvn -q -DskipTests package
java -jar target/gerenciador-eventos.jar
