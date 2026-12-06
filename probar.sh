#!/bin/bash
# Compila todo y ejecuta las pruebas (no abren ventanas). Linux/macOS.
# Si existe lib/sqlite-jdbc-*.jar también prueba la base de datos real.
cd "$(dirname "$0")"
JAR=$(ls lib/sqlite-jdbc-*.jar 2>/dev/null | head -1)
CP="out${JAR:+:$JAR}"
rm -rf out && ./compilar.sh || exit 1
mkdir -p datos
echo "=== Lógica de negocio ===";    java -Dstdout.encoding=UTF-8 -cp "$CP" biblioteca.pruebas.PruebasLogica || exit 1
echo "=== Conversión a tablas ===";  java -Dstdout.encoding=UTF-8 -cp "$CP" biblioteca.pruebas.PruebasMapeo || exit 1
echo "=== Interfaz gráfica ===";     java -Djava.awt.headless=true -Dstdout.encoding=UTF-8 -cp "$CP" biblioteca.vista.PruebasVista || exit 1
echo "=== Base de datos (JDBC) ==="; java -Dstdout.encoding=UTF-8 -cp "$CP" biblioteca.pruebas.PruebasBaseDatos
