#!/bin/bash

echo "================================================"
echo " Sistema de Ventas e Inventario"
echo " Iniciando aplicación..."
echo "================================================"
echo

# Verificar si Java está instalado
if ! command -v java &> /dev/null; then
    echo "ERROR: Java no está instalado o no está en el PATH"
    echo "Por favor instale Java 17 o superior"
    exit 1
fi

# Mostrar versión de Java
echo "Versión de Java:"
java -version
echo

# Verificar si Maven está instalado
if ! command -v mvn &> /dev/null; then
    echo "ADVERTENCIA: Maven no está instalado"
    echo "Intentando ejecutar con Java directamente..."
    run_with_java
else
    echo "Compilando proyecto con Maven..."
    mvn clean compile
    
    if [ $? -ne 0 ]; then
        echo "ERROR: No se pudo compilar el proyecto"
        exit 1
    fi
    
    echo "Ejecutando aplicación con Maven..."
    mvn javafx:run
    
    if [ $? -ne 0 ]; then
        echo "ERROR: No se pudo ejecutar la aplicación con Maven"
        echo "Intentando con Java directamente..."
        run_with_java
    fi
fi

function run_with_java() {
    echo "Ejecutando con Java..."
    java -cp "target/classes:target/dependency/*" app.SistemaVentasApp
    
    if [ $? -ne 0 ]; then
        echo "ERROR: No se pudo ejecutar la aplicación"
        echo "Verifique que el proyecto esté compilado correctamente"
        exit 1
    fi
}

echo
echo "================================================"
echo " Aplicación finalizada"
echo "================================================"

