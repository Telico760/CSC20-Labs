#!/usr/bin/env bash
set -e
rm -rf out
mkdir -p out dist
javac --release 8 -d out src/matrix/*.java
printf "Main-Class: matrix.MatrixCalculatorApp\n" > MANIFEST.MF
jar cfm dist/MatrixCalculator.jar MANIFEST.MF -C out .
rm MANIFEST.MF
echo "Built dist/MatrixCalculator.jar for Java 8+"
