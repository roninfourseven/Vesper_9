#!/bin/bash
set -euo pipefail

cd "$(dirname "$0")"

JAVA_HOME_BIN="/Library/Java/JavaVirtualMachines/jdk-23.0.1.jdk/Contents/Home/bin"
if [ ! -x "$JAVA_HOME_BIN/jpackage" ]; then
    JAVA_HOME_BIN="$(dirname "$(which jpackage)")"
fi

echo "Compiling Bigger_Adventure..."
rm -rf out dist/input dist/mac
mkdir -p out dist/input dist/mac

"$JAVA_HOME_BIN/javac" -d out src/*.java
"$JAVA_HOME_BIN/jar" --create --file dist/BiggerAdventure.jar --main-class Main -C out .
cp dist/BiggerAdventure.jar dist/input/

echo "Packaging self-contained macOS app-image..."
"$JAVA_HOME_BIN/jpackage" \
    --type app-image \
    --name BiggerAdventure \
    --input dist/input \
    --main-jar BiggerAdventure.jar \
    --main-class Main \
    --dest dist/mac \
    --add-modules java.base \
    --app-version 1.0.0 \
    --description "Station Vesper-9: Bigger Adventure"

cat > "dist/mac/Play BiggerAdventure.command" <<'EOF'
#!/bin/bash
cd "$(dirname "$0")"
exec "./BiggerAdventure.app/Contents/MacOS/BiggerAdventure"
EOF
chmod +x "dist/mac/Play BiggerAdventure.command"

rm -rf dist/input
echo "Done! macOS executable created at:"
echo "  dist/mac/BiggerAdventure.app/Contents/MacOS/BiggerAdventure"
echo "  dist/mac/Play BiggerAdventure.command (double-clickable in Finder)"
