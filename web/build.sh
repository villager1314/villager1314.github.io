#!/bin/sh
# Kotlin 2.2.21 compiler distribution, or KOTLIN_LIB pointing at its libraries.
set -eu
cd "$(dirname "$0")/.."
lib=${KOTLIN_LIB:-"${KOTLIN_HOME:?Set KOTLIN_HOME or KOTLIN_LIB}/lib"}
stdlib=$(find "$lib" -name 'kotlin-stdlib-js*.klib' | head -1)
test -f "$stdlib"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
compile() {
    java -cp "$lib/*" org.jetbrains.kotlin.cli.js.K2JSCompiler -libraries "$stdlib" -ir-output-name space "$@"
}
compile -Xir-produce-klib-file -ir-output-dir "$work" web/Space.kt
compile -Xir-produce-js -Xir-dce -Xir-minimized-member-names -Xinclude="$work/space.klib" -ir-output-dir "$work/out"
cp "$work/out/space.js" assets/space.js
