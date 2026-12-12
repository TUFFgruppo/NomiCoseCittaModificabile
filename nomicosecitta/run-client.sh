#!/usr/bin/env bash
set -euo pipefail
java --module-path lib --add-modules javafx.controls,javafx.fxml -cp out Main
