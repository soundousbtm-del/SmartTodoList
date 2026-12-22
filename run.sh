#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
echo "Compiling Java backend..."
javac -d out backend/src/smarttask/*.java
echo "Starting Daylight at http://localhost:8081"
java -cp out smarttask.Main 8081