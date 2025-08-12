@echo off
echo ================================================
echo  Sistema de Ventas e Inventario
echo  Compilación Manual (sin Maven)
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

echo Creando directorios...
if not exist "target\classes" mkdir target\classes
if not exist "target\classes\model" mkdir target\classes\model
if not exist "target\classes\service" mkdir target\classes\service
if not exist "target\classes\app" mkdir target\classes\app

echo.
echo Compilando clases del modelo...
javac -d target\classes src\main\java\model\*.java
if %errorlevel% neq 0 (
    echo ERROR: No se pudieron compilar las clases del modelo
    pause
    exit /b 1
)

echo Compilando servicios...
javac -cp target\classes -d target\classes src\main\java\service\*.java
if %errorlevel% neq 0 (
    echo ERROR: No se pudieron compilar los servicios
    pause
    exit /b 1
)

echo.
echo NOTA: Para compilar la interfaz gráfica necesita JavaFX
echo Las clases del modelo y servicios se compilaron correctamente.
echo Para ejecutar la aplicación completa, use Maven o configure JavaFX manualmente.

echo.
echo ================================================
echo  Compilación de clases base completada
echo ================================================
pause

