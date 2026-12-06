#!/bin/bash
# Compila el proyecto (usa el módulo jdk.compiler, equivale a javac). Solo Linux/macOS.
cd "$(dirname "$0")"
mkdir -p out
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d out $(find biblioteca -name '*.java') "$@"
