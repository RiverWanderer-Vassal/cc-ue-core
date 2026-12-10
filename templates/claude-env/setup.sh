#!/bin/bash
# Setup script for the Claude Code cloud environment used by the UE projects (cc-ue-core docs/repo-standard.md,
# "Claude Code environment"). Paste it into the environment's Setup script at claude.ai/code, or run it by hand in a
# session. Safe to run more than once. It installs nothing secret and needs no credentials: the session's git proxy
# gives access to the repos attached to the environment.
set -uo pipefail
H=${UE_HOME:-/home/claude}
V=${VASSAL_HOME:-$H/vassal}
say() { echo "[ue-setup] $*"; }

# 1. Java: any JDK 17 or later (builds use --release 11).
if ! javac -version >/dev/null 2>&1; then
  say "installing a JDK"
  (apt-get update -qq && apt-get install -y -qq openjdk-17-jdk-headless) || say "WARNING: no JDK installed"
fi

# 2. Tools the builds and harnesses use: Xvfb (UI harnesses, LoadCheck), Ghostscript and PyMuPDF (CCN tile and art
#    builds), bzip2 (the VASSAL download), zip/unzip (packaging).
missing=""
for c in Xvfb gs bzip2 zip unzip; do command -v "$c" >/dev/null 2>&1 || missing="$missing $c"; done
if [ -n "$missing" ]; then
  say "installing:$missing"
  pk=""; for c in $missing; do case $c in Xvfb) pk="$pk xvfb";; gs) pk="$pk ghostscript";; *) pk="$pk $c";; esac; done
  (apt-get update -qq && apt-get install -y -qq $pk) || say "WARNING: could not install$pk"
fi
python3 -c "import fitz" 2>/dev/null || pip install -q --break-system-packages pymupdf || say "WARNING: no PyMuPDF"

# 3. VASSAL: 3.8.1 is the build and test version; 3.8.0 is kept to check modules still load on it.
mkdir -p "$V"
for ver in 3.8.1 3.8.0; do
  [ -d "$V/VASSAL-$ver/lib" ] && continue
  say "downloading VASSAL $ver"
  tmp=$(mktemp -d)
  if curl -sSfL -o "$tmp/v.tar.bz2" "https://github.com/vassalengine/vassal/releases/download/$ver/VASSAL-$ver-linux.tar.bz2"; then
    tar -xjf "$tmp/v.tar.bz2" -C "$V"
  else say "WARNING: VASSAL $ver download failed"; fi
  rm -rf "$tmp"
done

# 4. Git: shallow clones track only main; also fetch Claude's branches (cc-ue-core CLAUDE.md, "Git").
for d in "$H"/*/; do
  [ -d "$d/.git" ] || continue
  git -C "$d" config --get-all remote.origin.fetch 2>/dev/null | grep -q 'refs/heads/claude/' \
    || git -C "$d" config --add remote.origin.fetch '+refs/heads/claude/*:refs/remotes/origin/claude/*'
done

say "done: $(javac -version 2>&1 | tail -1); VASSAL in $V: $(ls -d "$V"/VASSAL-* 2>/dev/null | xargs -n1 basename | tr '\n' ' ')"
