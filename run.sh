#!/usr/bin/env bash
# ===== Cocoon and Silk Marketplace - Linux / macOS run script =====
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -d out $(find src -name "*.java") || { echo "Compilation failed. Install JDK 11+"; exit 1; }

if [ "$1" = "test" ]; then
  java -cp out com.cocoonsilk.TestRunner
else
  echo "Open http://localhost:8080 in your browser"
  java -cp out com.cocoonsilk.Main 8080
fi
