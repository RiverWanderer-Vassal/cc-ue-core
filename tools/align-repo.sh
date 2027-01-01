#!/usr/bin/env bash
# Align a UE game repo with core's repo standard (docs/repo-standard.md).
# Usage: tools/align-repo.sh <path to game repo> [--check]
# Syncs the marked blocks and files from templates/repo/ and removes tracked junk. Idempotent: run it on every
# alignment; --check only reports drift (exit 1 if any). Commit the result on a claude/* branch and open a PR.
set -u
CORE="$(cd "$(dirname "$0")/.." && pwd)"; T="$CORE/templates/repo"
R="${1:?usage: align-repo.sh <repo> [--check]}"; CHECK="${2:-}"
cd "$R" || exit 2
DRIFT=0
note(){ echo "  $1"; DRIFT=1; }

# Replace the block between ">>> $2" and "<<< $2" markers in file $1 with template $3, or append it.
# $4 (optional): a regex for an old unmarked section to replace (from that line to the end of the file).
sync_block(){
  local f="$1" tag="$2" tpl="$3" old="${4:-}" want got
  want="$(cat "$tpl")"
  [ -f "$f" ] || touch "$f"
  if grep -q ">>> $tag" "$f"; then
    got="$(sed -n "/>>> $tag/,/<<< $tag/p" "$f")"
    [ "$got" == "$want" ] && return
    note "$f: $tag block out of date"; [ -n "$CHECK" ] && return
    python3 -I - "$f" "$tag" "$tpl" <<'EOF'
import sys,re
f,tag,tpl=sys.argv[1:]; s=open(f).read(); w=open(tpl).read().rstrip('\n')
lines=s.split('\n'); a=next(i for i,l in enumerate(lines) if '>>> '+tag in l); b=next(i for i,l in enumerate(lines) if '<<< '+tag in l)
open(f,'w').write('\n'.join(lines[:a]+w.split('\n')+lines[b+1:]))
EOF
  elif [ -n "$old" ] && grep -qE "$old" "$f"; then
    note "$f: unmarked $tag section"; [ -n "$CHECK" ] && return
    python3 -I - "$f" "$old" "$tpl" <<'EOF'
import sys,re
f,old,tpl=sys.argv[1:]; lines=open(f).read().split('\n'); w=open(tpl).read().rstrip('\n')
i=next(i for i,l in enumerate(lines) if re.search(old,l)); open(f,'w').write('\n'.join(lines[:i]+w.split('\n'))+'\n')
EOF
  else
    note "$f: no $tag block"; [ -n "$CHECK" ] && return
    { [ -s "$f" ] && echo; cat "$tpl"; } >> "$f"
  fi
}

sync_block .gitignore "cc-ue-core common" "$T/gitignore-common"
sync_block CLAUDE.md "cc-ue-core core section" "$T/claude-core.md" '^## Core \(cc-ue-core\)'
sync_block README.md "cc-ue-core workflow" "$T/readme-workflow.md"

mkdir -p .github
if ! cmp -s "$T/.github/pull_request_template.md" .github/pull_request_template.md; then
  note ".github/pull_request_template.md differs"; [ -z "$CHECK" ] && cp "$T/.github/pull_request_template.md" .github/
fi
mkdir -p tools
if ! cmp -s "$T/tools/vassal-lib.sh" tools/vassal-lib.sh; then
  note "tools/vassal-lib.sh differs"; [ -z "$CHECK" ] && { mkdir -p tools; cp "$T/tools/vassal-lib.sh" tools/vassal-lib.sh; chmod +x tools/vassal-lib.sh; }
fi
if ! cmp -s "$T/tools/sync-core.sh" tools/sync-core.sh; then
  note "tools/sync-core.sh differs"; [ -z "$CHECK" ] && { cp "$T/tools/sync-core.sh" tools/sync-core.sh; chmod +x tools/sync-core.sh; }
fi
if ! cmp -s "$T/tools/jdk-check.sh" tools/jdk-check.sh; then
  note "tools/jdk-check.sh differs"; [ -z "$CHECK" ] && { cp "$T/tools/jdk-check.sh" tools/jdk-check.sh; chmod +x tools/jdk-check.sh; }
fi
for f in mac-build.sh deliver.sh test-all.sh; do   # Mac builds outside iCloud (docs/workflow.md); test-all.sh, one test command (workflow.md, "Tests")
  if ! cmp -s "$T/tools/$f" "tools/$f"; then note "tools/$f differs"; [ -z "$CHECK" ] && { cp "$T/tools/$f" "tools/$f"; chmod +x "tools/$f"; }; fi
done
if [ -z "$CHECK" ]; then mkdir -p tools/i18n; fi
for f in i18n/lessons.py; do   # lesson translations (core ccue.lesson.LessonText; docs/CHANGES.md v0.211.0)
  if ! cmp -s "$T/tools/$f" "tools/$f"; then note "tools/$f differs"; [ -z "$CHECK" ] && cp "$T/tools/$f" "tools/$f"; fi
done
for f in standards_check.py; do   # the build check against core's register of standards (docs/standards-register.md)
  if ! cmp -s "$T/tools/$f" "tools/$f"; then note "tools/$f differs"; [ -z "$CHECK" ] && cp "$T/tools/$f" "tools/$f"; fi
done
for f in release_guide.py release_guide_core.md; do   # the release guide generator and core's part of it (docs/release-guide.md)
  if ! cmp -s "$T/tools/$f" "tools/$f"; then note "tools/$f differs"; [ -z "$CHECK" ] && cp "$T/tools/$f" "tools/$f"; fi
done
if ! cmp -s "$T/tools/core-drift-check.sh" tools/core-drift-check.sh; then
  note "tools/core-drift-check.sh differs"; [ -z "$CHECK" ] && { cp "$T/tools/core-drift-check.sh" tools/core-drift-check.sh; chmod +x tools/core-drift-check.sh; }
fi
if [ -f core/SYNCED_FROM.txt ]; then
  # core/ exactly as the tag it names: an edit in a game's copy is undone by the next sync (core-drift-check.sh)
  out="$(GAME_ROOT="$PWD" bash "$T/tools/core-drift-check.sh" "$CORE" 2>&1)" || note "core/ differs from its tag: $(echo "$out" | grep -c '^DRIFT') file(s); $(echo "$out" | grep '^DRIFT' | head -3 | sed 's/^DRIFT: //' | paste -sd ';' -)"
else note "no core/ (run tools/sync-core.sh <tag>)"; fi
mkdir -p .github/workflows
for wf in release-tag.yml quick-tests.yml; do   # quick-tests.yml: the quick tests on every merge (docs/workflow.md, "Quick tests")
  if ! cmp -s "$T/.github/workflows/$wf" ".github/workflows/$wf"; then
    note ".github/workflows/$wf differs"; [ -z "$CHECK" ] && cp "$T/.github/workflows/$wf" .github/workflows/
  fi
done

junk="$(git ls-files | grep -E '(^|/)__pycache__/|\.pyc$|\.class$|\.DS_Store$' || true)"
if [ -n "$junk" ]; then note "tracked junk: $(echo "$junk" | wc -l) file(s)"; [ -z "$CHECK" ] && echo "$junk" | xargs git rm -q --cached; fi

for f in module/CHANGELOG.txt module/CREDITS.txt module/LICENSE.txt module/buildFile.xml module/moduledata tools/package.sh tools/dev_build.sh docs/handover.md; do
  [ -e "$f" ] || note "missing $f (repo standard)"
done

[ "$DRIFT" = 0 ] && echo "  aligned"
[ -n "$CHECK" ] && exit $DRIFT || exit 0
