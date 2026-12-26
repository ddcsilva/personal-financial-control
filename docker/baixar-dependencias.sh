#!/bin/sh
set -eu

# Executado no estágio de compilação, com o JDK disponível para abrir o ZIP.
mkdir -p web-lib test-lib lib
while read -r destino hash origem; do
    case "$destino" in
        ''|'#'*) continue ;;
    esac
    case "$origem" in
        https://*) url="$origem" ;;
        *) url="https://repo.maven.apache.org/maven2/$origem" ;;
    esac
    arquivo="$destino/${origem##*/}"
    curl -fsSL --proto '=https' --retry 3 --connect-timeout 15 --max-time 120 -o "$arquivo" "$url"
    printf '%s  %s\n' "$hash" "$arquivo" | sha256sum -c -
    if [ "$arquivo" = web-lib/primefaces-3.0.zip ]; then
        (cd web-lib && jar xf primefaces-3.0.zip primefaces-3.0.jar)
        echo '67a297a729206ba5fff9c39b7cb818ad07ab816bf1a63c5e01076770da7c9ed0  web-lib/primefaces-3.0.jar' | sha256sum -c -
        rm "$arquivo"
    fi
done < dependencias.lock
