#!/bin/bash
# Does this Vassal still run the UE modules? (cc-ue-core docs/vassal-compat.md)
#   tools/vassal-compat/vassal-compat.sh <vassal> [module.vmod ...]
# <vassal> is a release ("3.8.4"), "3.9" or another upstream branch name ("release-3.9", built from source), a fork
# branch as owner/branch ("riverwanderer/about-screen-rationalisation-3.9"), or a Vassal lib folder (on a Mac:
# /Applications/VASSAL-3.8.4.app/Contents/Resources/lib). Give each module's full AND Guest .vmod.
# Writes a report to $OUT (default /tmp/vassal-compat/<vassal>/report.txt) and exits 1 if anything failed.
set -uo pipefail
here=$(cd "$(dirname "$0")" && pwd); core=$(cd "$here/../.." && pwd)
want=${1:?usage: vassal-compat.sh <vassal> [module.vmod ...]}; shift
H=${VASSAL_HOME:-/home/claude/vassal}; mkdir -p "$H"
tag=$(echo "$want" | tr '/ ' '__'); OUT=${OUT:-/tmp/vassal-compat/$tag}; mkdir -p "$OUT"; R="$OUT/report.txt"; : > "$R"
log() { echo "$*" | tee -a "$R"; }

# 1. the Vassal lib folder
if [ -d "$want" ]; then L=$want
elif [[ "$want" =~ ^3\.[0-9]+\.[0-9]+$ ]]; then
  L="$H/VASSAL-$want/lib"
  if [ ! -d "$L" ]; then t=$(mktemp -d); curl -sSfL -o "$t/v.tar.bz2" "https://github.com/vassalengine/vassal/releases/download/$want/VASSAL-$want-linux.tar.bz2" && tar -xjf "$t/v.tar.bz2" -C "$H"; rm -rf "$t"; fi
else
  # a branch: compile Vassal's sources with the third-party jars of the newest 3.8 release plus any the branch adds
  repo=https://github.com/vassalengine/vassal; br=$want
  [ "$want" = "3.9" ] && br=release-3.9
  if [[ "$want" == */* ]]; then repo=https://github.com/${want%%/*}/vassal; br=${want#*/}; fi
  L="$H/VASSAL-$tag/lib"; src="$H/src-$tag"
  rm -rf "$src" "$L"; mkdir -p "$L"
  GIT_LFS_SKIP_SMUDGE=1 git clone -q --depth 1 -b "$br" "$repo" "$src" || { log "COMPAT RESULT FAIL could not fetch $repo $br"; exit 1; }
  base=$(ls -d "$H"/VASSAL-3.8.*/lib 2>/dev/null | sort -V | tail -1)
  [ -z "$base" ] && { "$0" 3.8.4 >/dev/null; base="$H/VASSAL-3.8.4/lib"; }
  cp "$base"/*.jar "$L"/; rm -f "$L/Vengine.jar"
  # jars the branch needs that the release did not ship (Maven Central; versions from the branch's poms)
  for g in com.github.zafarkhaja:java-semver com.github.spotbugs:spotbugs-annotations com.fasterxml.jackson.core:jackson-databind com.fasterxml.jackson.core:jackson-core com.fasterxml.jackson.core:jackson-annotations; do
    grp=${g%%:*}; art=${g#*:}
    ls "$L/$art"-[0-9]*.jar >/dev/null 2>&1 && continue
    v=$(grep -h -A3 "<artifactId>$art</artifactId>" "$src"/pom.xml "$src"/vassal-app/pom.xml | grep -m1 -oE '<version>[^<]+' | cut -d'>' -f2)
    case "$v" in \$*) p=${v:2:${#v}-3}; v=$(grep -h -m1 -oE "<$p>[^<]+" "$src"/pom.xml "$src"/vassal-app/pom.xml | head -1 | cut -d'>' -f2);; esac
    [ -z "$v" ] && continue
    c="$H/jars/$art-$v.jar"; mkdir -p "$H/jars"   # kept: Maven Central answers 429 to repeated fetches
    [ -s "$c" ] || curl -sSfL --retry 4 --retry-delay 15 --retry-all-errors -o "$c" "https://repo1.maven.org/maven2/${grp//.//}/$art/$v/$art-$v.jar" || log "could not fetch $art $v"
    [ -s "$c" ] && cp "$c" "$L/"
  done
  cls=$(mktemp -d)
  (cd "$src/vassal-app/src/main/java" && javac -nowarn -encoding UTF-8 --release 17 -proc:none -cp "$L/*" -d "$cls" $(find . -name '*.java')) > "$OUT/vassal-build.log" 2>&1 \
    || { log "COMPAT RESULT FAIL Vassal $want did not compile here (see $OUT/vassal-build.log)"; exit 1; }
  cp -r "$src/vassal-app/src/main/resources/." "$cls/"
  (cd "$cls" && jar cf "$L/Vengine.jar" .); rm -rf "$cls"
fi
[ -f "$L/Vengine.jar" ] || { log "COMPAT RESULT FAIL no Vengine.jar in $L"; exit 1; }
log "== Vassal $want ($L) on $(java -version 2>&1 | grep -m1 version)"

# 2. core and every game compile against it (the API they call is still there)
status=0
o=$(mktemp -d)
if javac -nowarn -Xlint:-options --release 11 -encoding UTF-8 -cp "$L/*" -d "$o" $(find "$core/engine/src" "$core/ui" "$core/vassal" -name '*.java' -not -path '*/test/*') > "$OUT/core-compile.log" 2>&1; then log "COMPILE core OK"; else log "COMPILE core FAIL (see $OUT/core-compile.log)"; status=1; fi
for g in ccnapoleonics-ue ccancients-ue ccmedieval-ue ccsamuraibattles-ue; do
  d="$core/../$g"; [ -d "$d/vassal/src" ] || { log "COMPILE $g skipped (no clone beside core)"; continue; }
  go=$(mktemp -d)
  if javac -nowarn -Xlint:-options --release 11 -encoding UTF-8 -cp "$L/*" -d "$go" $(find "$d/engine/src" "$d/core" "$d/vassal/src" -name '*.java' -not -path '*/test/*' 2>/dev/null) > "$OUT/$g-compile.log" 2>&1; then log "COMPILE $g OK"; else log "COMPILE $g FAIL (see $OUT/$g-compile.log)"; status=1; fi
  rm -rf "$go"
done

# 3. every hidden member and Vassal string the modules use
javac -nowarn -cp "$o:$L/*" -d "$o" "$here/HookProbe.java" 2>/dev/null
java -Dstdout.encoding=UTF-8 -cp "$o:$L/*" HookProbe 2>/dev/null | grep '^PROBE' | tee -a "$R"; [ "${PIPESTATUS[0]}" = 0 ] || status=1

# 4. each module loaded on its own, headless, in a fresh Vassal home (UeCompat alone with Vassal: core's classes on the
#    classpath would stand in for the module's own copy)
p=$(mktemp -d); javac -nowarn -cp "$L/*" -d "$p" "$here/UeCompat.java" 2>/dev/null
for m in "$@"; do
  n=$(basename "$m" .vmod); home=$(mktemp -d)
  log "-- $n"
  HOME=$home timeout 600 xvfb-run -a -s "-screen 0 1440x900x24" java -Dstdout.encoding=UTF-8 -Duser.home="$home" -cp "$p:$L/*" UeCompat "$m" "$OUT/$n.png" > "$OUT/$n.out" 2>&1
  grep '^COMPAT' "$OUT/$n.out" | tee -a "$R"
  if ! grep -q '^COMPAT RESULT PASS' "$OUT/$n.out"; then
    status=1; grep -q '^COMPAT RESULT' "$OUT/$n.out" || log "COMPAT RESULT FAIL the check ended early (Vassal exited or hung): see $OUT/$n.out"
  fi
  el=$(find "$home" -name 'errorLog*' 2>/dev/null | head -1)
  if [ -n "$el" ]; then
    cp "$el" "$OUT/$n.errorLog"
    e=$(grep -c ' ERROR ' "$el"); h=$(grep -c 'UE hook failed' "$el")
    log "ERRORLOG $n: $e ERROR, $h hook failures"; grep -E ' ERROR |UE hook failed' "$el" | head -10 | sed 's/^/  /' | tee -a "$R"
    [ "$e" = 0 ] && [ "$h" = 0 ] || status=1
  else log "ERRORLOG $n: none found"; fi
  rm -rf "$home"
done
rm -rf "$o" "$p"
log "== RESULT $( [ $status = 0 ] && echo PASS || echo FAIL ) (report $R)"
exit $status
