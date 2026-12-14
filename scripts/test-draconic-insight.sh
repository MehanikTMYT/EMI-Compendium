#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
pkg=ru/mehtm/emicompendium/module/draconic
test=ru.mehtm.emicompendium.module.draconic.DraconicInsightCatalogTest
jdk=${JAVA_HOME:+$JAVA_HOME/bin/}
"${jdk}javac" -encoding UTF-8 --release 25 -Xlint:all -Werror -d "$tmp" \
    "src/main/java/$pkg/DraconicInsightCatalog.java" \
    "src/test/java/$pkg/DraconicInsightCatalogTest.java"
"${jdk}java" -cp "$tmp" "$test"
"${jdk}java" -cp "$tmp" "$test" --translation-keys > "$tmp/m1-keys"
python3 - "$tmp/m1-keys" <<'PY'
import json
from pathlib import Path
import sys

def unique_object(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError(f"duplicate translation key: {key}")
        result[key] = value
    return result

expected = set(Path(sys.argv[1]).read_text(encoding="utf-8").splitlines())
prefix = "emi_compendium.draconic_insight_ref."
lang = Path("src/main/resources/assets/emi_compendium/lang")
locale_keys = []
for locale in ("en_us", "ru_ru"):
    translations = json.loads((lang / f"{locale}.json").read_text(encoding="utf-8"),
                              object_pairs_hook=unique_object)
    locale_keys.append(set(translations))
    actual = {k for k in translations if k.startswith(prefix)}
    if actual != expected:
        raise SystemExit(f"{locale}: missing={sorted(expected - actual)}, extra={sorted(actual - expected)}")
    if any(not isinstance(translations[k], str) or not translations[k].strip() for k in expected):
        raise SystemExit(f"{locale}: empty or non-string translation")
if locale_keys[0] != locale_keys[1]:
    raise SystemExit("Full locale key sets differ")
print(f"PASS: EN/RU parity ({len(expected)} nonempty module keys, {len(locale_keys[0])} total per locale)")
PY
