@echo off
if exist out rmdir /s /q out
mkdir out
if not exist dist mkdir dist
javac --release 8 -d out src\matrix\*.java
if errorlevel 1 exit /b 1
echo Main-Class: matrix.MatrixCalculatorApp> MANIFEST.MF
jar cfm dist\MatrixCalculator.jar MANIFEST.MF -C out .
del MANIFEST.MF
echo Built dist\MatrixCalculator.jar for Java 8+
