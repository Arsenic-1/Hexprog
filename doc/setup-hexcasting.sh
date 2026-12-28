#!/usr/bin/env bash
# There's no published hexdoc-hexcasting package for Minecraft 1.21.1, so build one
# from Hex's source into .hexdoc-hexcasting/. Run this before `uv sync`.
# Needs git, uv, Python 3.12+ and (on headless Linux) xvfb.
set -euo pipefail

# commit on HexMod's 1.21 branch; bump this when you bump hexcasting in libs.versions.toml
HEX_COMMIT=cd5ea64e95c218eb5378332ac89fedfbf7a0fdbf

cd "$(dirname "$0")/.."
mkdir -p .hexdoc-hexcasting
cd .hexdoc-hexcasting
[ -d .git ] || git init -q
git fetch -q --depth 1 https://github.com/FallingColors/HexMod "$HEX_COMMIT"
git checkout -qf FETCH_HEAD
rm -f .python-version

export GITHUB_REPOSITORY=FallingColors/HexMod
export GITHUB_SHA="$HEX_COMMIT"
export GITHUB_PAGES_URL=https://hexcasting.hexxy.media
export UV_PYTHON="${UV_PYTHON:-3.12}"
unset VIRTUAL_ENV

uv sync -q --no-dev
if command -v xvfb-run >/dev/null; then
    xvfb-run --auto-servernum uv run --no-sync hexdoc build
else
    uv run --no-sync hexdoc build
fi
