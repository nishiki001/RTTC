# M5: steam (built 2026-12-23)
The draft below is from before it was built. What changed: the boiler holds its own water (buckets or pump) and burns coal; steam goes to whatever
touches the boiler; nothing spills from pipes; the crucible gives all 4 bronze with a steam blower instead of a second furnace. The reasons are in
`DECISIONS.md`, the numbers in `docs/wiki/Steam.md` and `docs/wiki/Pipes.md`.

### Draft: steam (from a Claude + Gemini Neon discussion, 2026-12-22)
- **Boiler:** single block, no steam pipes; engines touch it and share its steam evenly. Takes water from an adjacent water block. Made
  with bronze. Engines feed the M4 shaft network.
- **Machines that need steam:** trip hammer (3 ingots → 2 plates; an electric machine in M7 makes 1 from 1), pump, drill.
- **Idea (Anton, not decided):** early machines waste a little, later ones do not: steam upgrades for the bloomery and crucible, and a better
  alloy furnace that gives all 4 bronze.
- **Pipes:** visible items, spilling at open ends. Exit chosen on entry, re-checked at the centre and the end; limited
  bounces, capped items per pipe. Current contents are sent to players who come into range.
