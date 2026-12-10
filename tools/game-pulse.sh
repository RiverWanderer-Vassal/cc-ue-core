#!/usr/bin/env bash
# Game pulse: what has changed in each UE game repo since core last looked.
# Usage: tools/game-pulse.sh [workdir]   (default workdir: the parent of this repo)
# Needs each game repo attached to the session first (read access is enough).
# Writes docs/game-pulse.md; commit it so the next core session starts from this baseline.
set -u
CORE="$(cd "$(dirname "$0")/.." && pwd)"
WORK="${1:-$(dirname "$CORE")}"
OUT="$CORE/docs/game-pulse.md"
ORG=https://github.com/RiverWanderer-Vassal
GAMES="ccnapoleonics-ue ccancients-ue ccmedieval-ue ccsamuraibattles-ue"
# Shared files (README "What goes in core") and possibly-core candidates (docs/seeding.md).
SHARED='/(Action|Msg|GameError|Fair|Text|Overrides|Board|Game|Scenario|Decision|RandomPlayer|Art|Magnifier|SecureIcon|Controller|I18n|CombatAnim|BattleNotes|Sounds|Standalone|ViewOptions|ScenarioBrowser|Scenarios|PlayerAids|BoardCanvas|GamePanel|LogIcons|MiniAid|AutoLog|DiceService|Tours|BugReports|IssueReporter|CommandersGuide|Objectives|Tip|RuleBook|Tour|Soak|Peek|UiSoak|ClickPlay|Shot|CombatWindowCheck|FlipCheck|Previews|[A-Z0-9]+Harness|Replay)\.java$|/tools/(package|dev_build)\.sh$|/tools/(scen|i18n|rules|fig|dice-service|images)/|/tools/(sounds|sounds_real|cutouts|strip_icons|shrink_images)\.py$|/module/(LICENSE|CREDITS|SOUND_CREDITS)\.txt$|/module/buildFile\.xml$'

declare -A LAST
if [ -f "$OUT" ]; then
  while IFS='|' read -r _ g sha _; do g="$(echo "$g" | xargs)"; sha="$(echo "$sha" | tr -d ' `')"; [ -n "$g" ] && LAST[$g]="$sha"; done < <(grep -E '^\| ?cc[a-z]+-ue ?\|' "$OUT")
fi

TMP="$(mktemp)"
{
  echo "# Game pulse"
  echo
  echo "Last run: $(date -u '+%Y-%m-%d %H:%M UTC'). Made by \`tools/game-pulse.sh\`; the table is the baseline for the next run."
  echo
  echo "| Repo | main | Previous pulse |"
  echo "|---|---|---|"
} > "$TMP"
BODY="$(mktemp)"

for g in $GAMES; do
  d="$WORK/$g"
  if [ ! -d "$d/.git" ]; then
    git clone -q --depth 200 "$ORG/$g" "$d" 2>/dev/null || { echo "| $g | (not reachable: attach it to the session) | ${LAST[$g]:-} |" >> "$TMP"; continue; }
  fi
  git -C "$d" fetch -q --depth 200 origin main 2>/dev/null
  head="$(git -C "$d" rev-parse --short origin/main 2>/dev/null)"
  prev="${LAST[$g]:-}"
  echo "| $g | \`$head\` | ${prev:+\`$prev\`} |" >> "$TMP"
  {
    echo "## $g"
    echo
    if [ -n "$prev" ] && git -C "$d" cat-file -e "$prev" 2>/dev/null; then range="$prev..origin/main"; else range="origin/main~20..origin/main"; echo "_No usable baseline: showing the last 20 commits._"; echo; fi
    n="$(git -C "$d" rev-list --count "$range" 2>/dev/null || echo 0)"
    echo "**Commits:** $n"
    echo
    git -C "$d" log --format='- `%h` %ad %s' --date=format:'%d %b %H:%M' "$range" 2>/dev/null | head -40
    echo
    shared="$(git -C "$d" diff --name-only "$range" 2>/dev/null | sed 's|^|/|' | grep -E "$SHARED" | sed 's|^/||' | grep -v '^core/' || true)"   # core/ is core's own copy (sync-core.sh), never a game change
    echo "**Shared or candidate files changed** (port to core or note in docs/seeding.md):"
    if [ -n "$shared" ]; then echo "$shared" | sed 's/^/- /'; else echo "- none"; fi
    echo
    direct="$(git -C "$d" log --first-parent --format='%h %s' "$range" 2>/dev/null | grep -vE '\(#[0-9]+\)$|^[0-9a-f]+ Merge pull request' || true)"
    echo "**Commits on main not from a pull request** (docs/workflow.md):"
    if [ -n "$direct" ]; then echo "$direct" | sed 's/^/- /'; else echo "- none"; fi
    echo
    echo "**Repo standard** (\`tools/align-repo.sh --check\` on the local clone):"
    "$CORE/tools/align-repo.sh" "$d" --check 2>&1 | sed 's/^  /- /'
    echo
    cl="$(git -C "$d" ls-files 'module/CHANGELOG.txt' | head -1)"
    if [ -n "$cl" ]; then echo "**Latest changelog entry:**"; echo; echo '```'; git -C "$d" show origin/main:"$cl" 2>/dev/null | awk 'NR>1 && /^[0-9]+\.[0-9]+\.[0-9]+/{exit} {print}' | head -25; echo '```'; echo; fi
  } >> "$BODY"
done

echo >> "$TMP"; cat "$BODY" >> "$TMP"; mv "$TMP" "$OUT"; rm -f "$BODY"
echo "Wrote $OUT"
