#!/usr/bin/env bash
set -e

echo "============================================================"
echo "  Employee Management System (Java OOP Demonstration)"
echo "============================================================"
echo ""

mkdir -p bin

echo "[1/2] Compiling Java source files..."
javac -d bin src/com/ems/*.java src/com/ems/model/*.java src/com/ems/util/*.java src/com/ems/service/*.java src/com/ems/cli/*.java src/com/ems/web/*.java
echo "[OK] Compilation successful!"
echo ""

echo "[2/2] Launching Employee Management System..."
if [ "$1" == "--cli" ]; then
    java -cp bin com.ems.App --cli
else
    echo "Web server running at http://localhost:8080"
    java -cp bin com.ems.App
fi
