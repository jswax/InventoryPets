@echo off
echo Building ItemSkins Plugin...
echo.

REM Check if javac is available
where javac >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java compiler (javac) not found in PATH
    echo Please install Java JDK or add it to your PATH
    pause
    exit /b 1
)

echo Compiling Java files...
javac -cp "lib\*.jar" -d build\classes src\main\java\com\inventorypets\*.java src\main\java\com\inventorypets\commands\*.java src\main\java\com\inventorypets\listeners\*.java src\main\java\com\inventorypets\managers\*.java src\main\java\com\inventorypets\utils\*.java

if %errorlevel% neq 0 (
    echo ERROR: Compilation failed
    pause
    exit /b 1
)

echo.
echo Creating JAR file...
cd build\classes
jar cf ItemSkins.jar com\*
cd ..\..

echo.
echo Copying files to JAR...
cd build\classes
jar uf ItemSkins.jar ..\..\plugin.yml
jar uf ItemSkins.jar ..\..\src\main\resources\config.yml
cd ..\..

echo.
echo BUILD COMPLETE!
echo JAR file location: build\classes\ItemSkins.jar
echo.
echo To install:
echo 1. Copy build\classes\ItemSkins.jar to your server's plugins folder
echo 2. Restart your server
echo.
pause
