#!/usr/bin/env bash
# Publish a UE module version where "Help › Update this module…" finds it (docs/standards.md, "Update this module";
# Mark, 26 Nov 2026: GitHub releases "in sync with the vassal catalogue", "public readable", in vassal-module-issues).
#
#   tools/publish-release.sh <game> <version> --build full <full.vmod> [--build guest <guest.vmod> ...] --news <whatsnew.txt>
#                            [--library <Vassal library page URL>] [--force]
# Each --build names the build as the module passes it to ModuleUpdate (full, guest, public, v4, v5 …).
#
# <game> is the short name the module passes to ModuleUpdate (ccn, cca, ccm, ccsb, ccnep).
# Steps, in this order, so a module is never offered a version that is not out everywhere:
#   1. the Vassal module library must already show <version> (checked on --library's page; --force skips the check,
#      e.g. when the library page cannot be read from here);
#   2. a GitHub release <game>-v<version> in RiverWanderer-Vassal/vassal-module-issues (public), with the .vmod files;
#   3. releases/versions.json in that repository says this version is the newest (with size, SHA-256 and What's new).
# Needs: gh (signed in with write access to vassal-module-issues), python3, curl.
set -euo pipefail
REPO=RiverWanderer-Vassal/vassal-module-issues
game=$1; ver=$2; shift 2
names=(); files=(); news=""; lib=""; force=0
while [ $# -gt 0 ]; do case $1 in
  --build) names+=("$2"); files+=("$3"); shift 3;; --news) news=$2; shift 2;;
  --library) lib=$2; shift 2;; --force) force=1; shift;; *) echo "unknown option $1"; exit 2;; esac; done
[ ${#files[@]} -gt 0 ] || { echo "--build <name> <file.vmod> is needed"; exit 2; }
for f in "${files[@]}"; do [ -f "$f" ] || { echo "no file $f"; exit 2; }; done
[ -f "$news" ] || { echo "--news <file> is needed (this version's What's new)"; exit 2; }

if [ $force = 0 ]; then
  [ -n "$lib" ] || { echo "Give --library <the module's Vassal library page>, or --force once you have checked it shows $ver."; exit 2; }
  if ! curl -fsSL "$lib" | grep -q -- "$ver"; then echo "The Vassal library page does not show $ver yet. Upload it there first (or --force)."; exit 1; fi
fi

tag="$game-v$ver"
rel=$(gh api "repos/$REPO/releases/tags/$tag" --jq .id 2>/dev/null || true)
if [ -z "$rel" ]; then
  rel=$(gh api -X POST "repos/$REPO/releases" -f tag_name="$tag" -f target_commitish=main -f name="$tag" \
        -F body=@"$news" --jq .id)
fi
upload() {   # file, asset name
  local f=$1 name=$2
  gh api -X POST -H "Content-Type: application/octet-stream" --input "$f" \
    "https://uploads.github.com/repos/$REPO/releases/$rel/assets?name=$(python3 -c 'import sys,urllib.parse;print(urllib.parse.quote(sys.argv[1]))' "$name")" --jq .browser_download_url
}
spec=(); used=" "
for i in "${!files[@]}"; do
  a=$(basename "${files[$i]}")   # the file's own name, or "<build>-<name>" when two builds share a name
  case "$used" in *" $a "*) a="${names[$i]}-$a";; esac; used="$used$a "
  spec+=("${names[$i]}" "${files[$i]}" "$(upload "${files[$i]}" "$a")")
done

# versions.json: read, set this game's builds, write back (the last step)
cur=$(gh api "repos/$REPO/contents/releases/versions.json" 2>/dev/null || echo '{}')
python3 - "$game" "$ver" "$news" "$cur" "${spec[@]}" > /tmp/versions.$$.json <<'PY'
import sys, json, hashlib, os, base64, datetime
game, ver, news, cur = sys.argv[1:5]; spec = sys.argv[5:]
c = json.loads(cur); v = json.loads(base64.b64decode(c["content"])) if "content" in c else {}
text = open(news, encoding="utf-8").read().strip()
def entry(f, u):
    return {"version": ver, "date": datetime.date.today().isoformat(), "url": u, "size": os.path.getsize(f),
            "sha256": hashlib.sha256(open(f, "rb").read()).hexdigest(), "news": text}
g = v.setdefault(game, {})
for i in range(0, len(spec), 3): g[spec[i]] = entry(spec[i + 1], spec[i + 2])
print(json.dumps(v, indent=2, ensure_ascii=False))
PY
sha=$(echo "$cur" | python3 -c 'import sys,json; print(json.load(sys.stdin).get("sha",""))')
args=(-X PUT "repos/$REPO/contents/releases/versions.json" -f message="versions.json: $tag" -f content="$(base64 -w0 /tmp/versions.$$.json 2>/dev/null || base64 -i /tmp/versions.$$.json)")
[ -n "$sha" ] && args+=(-f sha="$sha")
gh api "${args[@]}" --jq .commit.html_url
rm -f /tmp/versions.$$.json
echo "Published $tag (${names[*]})"
