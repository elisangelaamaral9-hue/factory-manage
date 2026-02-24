#!/bin/bash
# Production Optimizer - Execute Script for Linux/Mac

set -e

cd "$(dirname "$0")"

echo "==========================================="
echo "    Production Optimizer - Startup"
echo "==========================================="
echo ""

# Verificar se Maven está instalado
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven não encontrado. Instale Maven ou adicione ao PATH."
    exit 1
fi

# Compilar
echo "[1/3] Compilando projeto..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "ERROR: Falha na compilação!"
    exit 1
fi

# Localizar JAR
JAR_FILE=$(find target -name "production-optimizer*.jar" ! -name "*.original" 2>/dev/null | head -1)

if [ -z "$JAR_FILE" ]; then
    echo "ERROR: JAR não encontrado em target/"
    exit 1
fi

echo "[2/3] JAR encontrado: $JAR_FILE"
echo ""

# Executar
echo "[3/3] Iniciando aplicação..."
echo ""
echo "===================================="
echo "Spring Boot iniciando na porta 8080"
echo "===================================="
echo ""

java -jar "$JAR_FILE"

if [ $? -ne 0 ]; then
    echo ""
    echo "ERROR: Aplicação falhou ao iniciar"
    echo "Verifique se a porta 8080 está disponível"
    exit 1
fi
