# Conventions

- **Enforced mechanically — don't re-check by hand.** LF line endings, valid UTF-8 (no BOM, no stray
  Windows-1252 bytes), access wideners only under `<mod>/common/src/main/resources/`, `mod_version`
  format, and the changelog's leading `### Unreleased changes` are checked by `bun run lint` (git
  pre-commit hook, Claude post-edit hook, CI). The only CRLF files allowed are `.bat` and `.cmd`. The
  Claude hook also runs after Bash and PowerShell calls and checks every modified, staged, or untracked file, so
  a script that writes CRLF is caught right away. Claude pre-tool hooks (`scripts/hooks/pre-tool-guard.ts`)
  block `python3`, file writes from Windows PowerShell 5.1, and bare multi-mod `git commit`s. Enable the
  git hook once per clone: `git config core.hooksPath .githooks`.
- **demo-world (minekea)**: `minekea/demo-world/` is a deterministic showcase generator. Generated
  files (`demo_build.mcfunction`, manifests) are produced by `generate_layout.py` /
  `extract_jar_contents.py` — **never hand-edit them**; regenerate. See `minekea/demo-world/README.md`.
- **Container block-entity inventories**: pick the abstraction by capability, don't mix arbitrarily.
  - A block entity that should support **loot tables** (chest/barrel-like) extends
    `RandomizableContainerBlockEntity` and honors `trySaveLootTable`/`tryLoadLootTable` in its
    save/load. Don't also implement `ImplementedInventory` on these — its defaults are dead weight and
    it's easy to bypass the loot-table plumbing.
  - `ImplementedInventory` (chimeric-lib) is for inventories that are **not** loot-table-capable —
    typically item-backed or purpose-built containers (glass jar, shelf, display case, the hopper
    filter item). Back them with a `NonNullList.withSize(...)`.
  - `setItems` must preserve the fixed slot count: copy in place
    (`for i: items.set(i, incoming.get(i))`), never `clear()+addAll` on a fixed-size `NonNullList`
    (that can throw or let the size drift). Same fixed-size rule as `ImplementedInventory.clearContent`.
- **Writing files programmatically**: when scripting file output, pass `encoding="utf-8"` and
  `newline="\n"` to Python's `open(...)` (and `lineterminator="\n"` to `csv.writer`); Python on
  Windows otherwise writes CRLF. The lint rejects the result; this is how to avoid producing it.
- **Write non-code text in the maintainer's voice.** This covers changelogs, READMEs, in-game
  guides, `docs/`, ideas, test plans, code comments, KDoc/Javadoc, and commit and PR messages.
  Write like a modder explaining a feature to a player or another modder: friendly, direct, and
  to the point. The Enchanting Fixes and Pillager Tweaks READMEs and changelogs show the target.
  - **Talk like a person.** Call the reader "you". Use contractions in feature lists and asides
    ("doesn't", "won't"). In reference sections, prefer "does not" and "cannot". Passive voice and
    future tense are fine when they read better ("pacified pillagers will follow you").
  - **Say why it matters.** Name the problem a feature solves, then give a concrete example with
    real numbers ("So a player with 100 XP levels doesn't pay drastically more than a player with
    30 XP levels when something costs 3 levels"). Check every example against the code.
  - **Open a section with what it controls.** One sentence is enough ("These settings allow
    granular control over the maximum level of every enchantment"). Don't re-explain vanilla
    mechanics at length. A short opinion works ("In vanilla, the mechanics of anvils are
    complicated and difficult to remember").
  - **Let a sentence carry the whole thought.** Join related ideas with "so", "whose", or "instead
    of". Don't chop one idea into short, flat sentences. Split a sentence when you'd have to read
    it twice. Plain connectors are fine ("Note that", "Notably,", "Just how far is controlled by").
  - **Cut detail the reader doesn't need.** A feature list isn't the manual. Give a few examples,
    then "and more" or "etc.". Leave IDs, tags, file paths, internal names, server-sync notes, and
    rare edge cases to the in-game guide, or leave them out.
  - **State a default once.** Put it in the section heading ("Fixed XP costs (default: on)") or in
    one note above a list. Don't repeat it in every sentence.
  - **Feature lists** (README "Current Features", changelog "New Features"):
    - Write `**Name**: description`. The description can be a fragment.
    - Put dependencies at the end: "(Requires pacified pillagers)".
    - Use nested bullets for modes, levels, or variants.
    - Keep the changelog entry of a new mod the same as its README entry.
  - **Reference sections** (mechanics, tables, caps): explain in plain prose, then use a table for
    numbers. Keep every number, limit, and warning accurate. Label a side note in bold:
    `**Exceptions**: ...`.
  - **Warnings**: use a `> [!CAUTION]` or `> [!WARNING]` block for real dangers. Describe the
    concrete consequence ("you may find yourself facing an armored zombie who can kill you with a
    single hit"). Don't write jokes. The maintainer adds those.
  - **Code comments** read like a note to a teammate. Explain why, never what the code already
    says. Use "we" for the mod, and contractions if they fit.
  - **Commit and PR messages**: keep the conventional-commit prefix, as
    [git.md](../releases/git.md) requires. Write a short, plain subject. Add a body only to say why.
  - **Wrap Markdown prose at 120 characters.** Indent a continuation line of a `*` bullet by 2
    spaces, and a nested bullet by 4. Don't wrap tables, code blocks, headings, or links. Wrap only
    the lines you write or change.
  - Write "data pack", as two words. Keep the vanilla "Data Packs" screen name and the `/datapack` command as
    they are.
  - Keep the exact spelling of identifiers, mod and library names, and commit prefixes.
  - Don't restyle text the maintainer wrote. Point out typos and factual errors instead.

  For example, write this:

  > **Pacified pillagers**: a pillager without a crossbow is treated as a passive mob. This means
  > villagers aren't afraid of it, iron golems won't attack it, and it doesn't stop you from sleeping.

  Not this:

  > **Pacified pillagers**: a pillager that holds no crossbow counts as a passive mob. Iron golems do
  > not attack it, villagers do not run from it. It does not pick up banners. Off by default.
- **Follow an existing naming convention over personal habit.** The maintainer defaults to hyphenated names
  (`{stencil}-candlelit-{count}.png`) but wants strong repo conventions followed instead (e.g. All Hallows
  Steve overlay textures use underscores: `creeper_lit_blue.png`). When asked to name a file or asset, check
  its neighbors, point out any mismatch, and default to the existing style without asking twice.
