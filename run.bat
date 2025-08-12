@echo off
echo ================================================
echo  Sistema de Ventas e Inventario
echo  Iniciando aplicacion...
echo ================================================
echo.

REM Verificar si Java está instalado
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java no está instalado o no está en el PATH
    echo Por favor instale Java 17 o superior
    pause
    exit /b 1
)

REM Verificar si Maven está instalado
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ADVERTENCIA: Maven no está instalado
    echo Intentando ejecutar con Java directamente...
    goto :run_with_java
)

echo Compilando proyecto con Maven...
call mvn clean compile

if %errorlevel% neq 0 (
    echo ERROR: No se pudo compilar el proyecto
    pause
    exit /b 1
)

echo Ejecutando aplicacion con Maven...
call mvn javafx:run

if %errorlevel% neq 0 (
    echo ERROR: No se pudo ejecutar la aplicacion con Maven
    echo Intentando con Java directamente...
    goto :run_with_java
)

goto :end

:run_with_java
echo Ejecutando con Java...
java -cp "target/classes;target/dependency/*" app.SistemaVentasApp

if %errorlevel% neq 0 (
    echo ERROR: No se pudo ejecutar la aplicacion
    echo Verifique que el proyecto esté compilado correctamente
    pause
    exit /b 1
)

:end
echo.
echo ================================================
echo  Aplicacion finalizada
echo ================================================
pause

