# Hexprog web book

```sh
bash doc/setup-hexcasting.sh   # once, and after changing HEX_COMMIT
uv sync --reinstall-package hexdoc-hexcasting
cp .env.example .env
uv run hexdoc serve
```

On headless Linux, prefix the last command with `xvfb-run`.

Great spells must be listed in
`doc/resources/data/hexcasting/tags/hexcasting/action/per_world_pattern.json`
(matching `HexprogActionTagProvider.kt`), or the book will show their stroke order.
