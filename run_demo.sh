#!/usr/bin/env bash
# Usage: ./run_demo.sh N   (N = 1..20); 17 temporarily sets SmsChannel.MIN_LENGTH = 12 and restores 11
set -e
cd "$(dirname "$0")"
N=$(printf "%02d" "$((10#${1:?Usage: ./run_demo.sh N  where N = 1..20}))")
FILE=$(ls demo/ru/edu/pr12/Demo${N}_*.java 2>/dev/null | head -1)
[ -n "$FILE" ] || { echo "Demo $N not found"; exit 1; }
CLS=ru.edu.pr12.$(basename "$FILE" .java)
SRC=src/ru/edu/pr12/SmsChannel.java
build() { rm -rf out && mkdir -p out && javac -encoding UTF-8 -d out $(find src -name "*.java") "$FILE"; }
if [ "$N" = "17" ]; then
  echo "===== BEFORE: MIN_LENGTH = 11 ====="; build; java -cp out "$CLS"
  sed -i 's/MIN_LENGTH = 11;/MIN_LENGTH = 12;/' "$SRC"
  trap 'sed -i "s/MIN_LENGTH = 12;/MIN_LENGTH = 11;/" "$SRC"' EXIT
  echo; echo "===== AFTER: MIN_LENGTH = 12 ====="; grep -n "MIN_LENGTH = 12" "$SRC"; build; java -cp out "$CLS"
  echo; echo 'SelfCheck with old expectations (check "+7999000000" must now be updated):'
  java -cp out ru.edu.pr12.SelfCheck | grep -E "^(Unit:|FAIL)" || true
else
  build; java -cp out "$CLS"
fi
