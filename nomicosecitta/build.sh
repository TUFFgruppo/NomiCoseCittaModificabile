#!/usr/bin/env bash
set -euo pipefail
mkdir -p out
javac --module-path lib --add-modules javafx.controls,javafx.fxml -d out $(find src -name '*.java')
echo "Compiled to out/"
echo "Server: java -cp out Server"
echo "Client: java --module-path lib --add-modules javafx.controls,javafx.fxml -cp out Main"
