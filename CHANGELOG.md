# Changelog

## 3.0-lakuna.1 (2026-12-04)
Paper 1.21.1 / Java 21 port of MagicLoot 3.0 (TheBusyBiscuit-plugin-archive/MagicLoot3, MIT).
The original was an Eclipse project with no build file; a Maven pom was created
(source dir src/, bundled .schematic files packaged as resources).

- Depends on the revived CS-CoreLib 1.7-lakuna.1 (provided). The vendored
  CSCoreLibSetup copy in this repo is excluded from compilation; the class comes
  from the CS-CoreLib plugin jar.
- Removed main.onEnable calls to the dead BukkitDev updater (setupUpdater 74010)
  and to setupMetrics (already a no-op upstream).
- Schematic.pasteSchematic rewritten: Material.getMaterial(int) and
  Block.setTypeIdAndData were removed from the API, so legacy numeric block IDs
  in the bundled .schematic files are converted by the new LegacyBlockMapper
  (ID+data -> modern BlockData: planks/logs/stairs/slabs by variant, beds,
  trapdoors, vines, rails, levers, terracotta/carpet colours, crops, etc.).
  Special blocks keep their behaviour: chests are filled with loot, spawners get
  a random configured mob type, skulls get a random rotation, and an emerald
  block in a building still becomes the Lost Librarian villager
  (PotionEffectType SLOW -> SLOWNESS, JUMP -> JUMP_BOOST).
- Bug fix (original defect): setupConfigs requests a "Tent" ruin, but no
  Tent.schematic exists in the source tree; loadRuin/loadBuilding dereferenced
  the null resource stream in their finally blocks and killed the whole enable
  on fresh installs. Missing resources are now skipped and stream closing is
  null-safe.
- Renames: PotionEffectType.HEAL -> INSTANT_HEALTH, Material.SKULL_ITEM ->
  SKELETON_SKULL, Sound.ENTITY_ENDERMEN_TELEPORT -> ENTITY_ENDERMAN_TELEPORT,
  EntityType.PIG_ZOMBIE -> ZOMBIFIED_PIGLIN, Material.WORKBENCH -> CRAFTING_TABLE.
- LostLibrarian menu: legacy STAINED_GLASS_PANE + data value replaced by the
  matching <COLOUR>_STAINED_GLASS_PANE material (helper stainedPane()).
- Slimefun 3.6 / EmeraldEnchants 2.0 integrations: those plugins cannot run on
  modern servers (their present-day successors use different APIs), so the code
  compiles against small hand-written stub classes (in stubs/, shaded into the
  jar) whose methods are inert. The guarded integration blocks therefore simply
  never activate, exactly as on a server without those plugins.
- Source files were converted from Cp1252 to UTF-8 (section-sign colour codes).
- Verified on survival2 (Paper 1.21.1): enables cleanly, extracts the 6 bundled
  ruin schematics + Lost_Library, and with ruin chance temporarily at 100% a
  freshly generated area contained pasted ruins (bookshelf structures, loot
  chests, spawners, cobblestone walls) with no ChunkPopulateEvent errors.
