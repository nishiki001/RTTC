# Art bible: Programmer Art style

Everything RTTC draws must sit next to vanilla's Programmer Art (pre-1.14 textures) without standing out.

- 16×16, no HD. Animations as vertical strips like vanilla.
- Machines look like those of IC2, GregTech 4, BuildCraft and Railcraft. `scripts/art/look.py` is the one place for it:
  - **Casings:** a clean colour with one sheen from corner to corner, a plain edge and four quiet rivets. Pale gray for machines, steel gray for the
    big generators, bronze, titanium, and white with yellow corners for the reactor. No blue-gray, no red.
  - **Pipes and cables:** one flat colour, slightly pale, no light and shadow. Pipes have no ring at the open end. The version for fluids has a line of beeswax inside.
  - **Fronts:** a strong, simple picture on the casing.
  - Scripts from before 2026-12-26 still draw the old casings: run `look.py` once over what they have drawn.
- Stone, earth and wood: per-pixel noise as in vanilla, small palettes (roughly 4–8 colours per texture).
- No modern-style dark outlines around items/blocks; lighting from the top-left, lightly.
- Prefer Minecraft's own textures. For a variant of something vanilla has, recolour the original at load time instead of
  drawing a new sprite: use `data/ModSpriteSourceProvider`, either with a palette from `scripts/art/palettes.py`
  (flint tools are darkened stone tools) or `rttc:brighten` (Classic's grass and leaves). A few of Mojang's
  textures, edited or not, may be committed where that is simpler; keep it to single textures, never whole sets.
- New shapes can come from Gemini's image model, with a vanilla texture as the reference: shrink to 16×16 and keep the
  result in `scripts/art/gemini/`. A script then gives related textures one set of colours, so an item looks like the
  block it makes (`scripts/art/adobe.py`).
- In Classic worlds, vanilla blocks and items newer than Programmer Art use Programmer Art+ (CC BY 4.0), imported by
  `scripts/art/import_programmer_art_plus.py`. Don't edit those files; keep the credits in README and `licenses/`.
- Reference: compare against vanilla programmer_art textures in the client jar, not modern textures.

## Post-1.14 vanilla blocks needing a programmer-art texture
(To be compiled: every block/item added in 1.14–1.21.1 that can generate or be obtained.)
