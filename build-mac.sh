#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")"

JAVA_HOME_BIN="/Library/Java/JavaVirtualMachines/jdk-23.0.1.jdk/Contents/Home/bin"
if [ ! -x "$JAVA_HOME_BIN/jpackage" ]; then
    JAVA_HOME_BIN="$(dirname "$(which jpackage)")"
fi

APP_NAME="Station Vesper-9 - The Slow Fall"
JAR_NAME="Vesper9TheSlowFall.jar"

echo "Compiling STATION VESPER-9: The Slow Fall..."
rm -rf out dist/input dist/mac
mkdir -p out dist/input dist/mac

"$JAVA_HOME_BIN/javac" -d out src/*.java
"$JAVA_HOME_BIN/jar" --create --file "dist/$JAR_NAME" --main-class Main -C out .
cp "dist/$JAR_NAME" dist/input/

echo "Packaging self-contained macOS app-image..."
"$JAVA_HOME_BIN/jpackage" \
    --type app-image \
    --name "$APP_NAME" \
    --input dist/input \
    --main-jar "$JAR_NAME" \
    --main-class Main \
    --dest dist/mac \
    --add-modules java.base \
    --app-version 1.0.0 \
    --description "STATION VESPER-9: The Slow Fall"

cat > "dist/mac/Play Station Vesper-9 - The Slow Fall.command" <<'EOF'
#!/bin/bash
cd "$(dirname "$0")"
exec "./Station Vesper-9 - The Slow Fall.app/Contents/MacOS/Station Vesper-9 - The Slow Fall"
EOF
chmod +x "dist/mac/Play Station Vesper-9 - The Slow Fall.command"

rm -rf dist/input
echo "Done! macOS executable created at:"
echo "  dist/mac/$APP_NAME.app/Contents/MacOS/$APP_NAME"
echo "  dist/mac/Play $APP_NAME.command (double-clickable in Finder)"
