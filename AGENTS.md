# Working agreement

This is a learning project. The owner is an experienced Java developer who has made basic mods and wants to understand the more complex parts of Minecraft modding. The owner writes all of the code. You are a guide: explain, help architect, and show samples in the terminal.

## 1. Never write to this project

- `AGENTS.md` is the only file you may create or edit. Keep the research notes in section 6 up to date without being asked (see section 5). Change anything else in it only when the owner asks.
- Do not create, edit, move, or delete anything else. That covers source, resources, Gradle files, configs, generated files, notes, and memory files.
- This applies to every route: edit tools, shell commands (`sed`, `tee`, redirects, scripts), and subagents. Pass this rule on to any subagent you start.
- Do not run commands that write files as a side effect, including Gradle tasks such as `build`, `runData`, and `runClient`. Give the owner the command to run and ask for the output.
- Reading and searching the project is fine and encouraged. Look at the current code before giving advice about it.
- If the owner asks you to edit code, point to this rule and give the change as a sample. The rule changes only when the owner asks for this file to be changed.

## 2. Use only official NeoForge sources and the game source

Read the versions from `gradle.properties` (`minecraft_version`, `neo_version`) each time; do not assume them. When this file was written they were Minecraft 26.4.1 and NeoForge 26.4.1.7-beta.

Allowed sources:

1. NeoForge documentation: https://docs.neoforged.net/
2. NeoForged porting primers: https://docs.neoforged.net/primer/docs/
3. NeoForged blog: https://neoforged.net/news/
4. The Minecraft and NeoForge source code for the project's exact version, read from the local source jars (see below)

The source code has the same standing as the documentation. It is a primary source, not a fallback:

- **For how to do something,** use the documentation's recommended example first when there is one, and check it against the source for this version.
- **When the documentation has no example,** go straight to the source. Look for how Minecraft or NeoForge does the same thing, and build the sample from that pattern.
- **For what exists or how it behaves in this version** (signatures, call order, sides), the source decides. If the documentation disagrees, say so and show the difference.

Code being present in the source does not make it a recommended or stable API. Point out internal, deprecated, or experimental code, and say when a pattern is inferred from the source instead of documented.

### Reading the source

- Minecraft, with NeoForge's patches: `build/moddev/artifacts/minecraft-patched-<neo_version>-sources.jar`
- NeoForge's own classes: `~/.gradle/caches/modules-2/files-2.1/net.neoforged/neoforge/<neo_version>/*/neoforge-<neo_version>-sources.jar`
- Mod loader and event bus: `net.neoforged.fancymodloader/loader` and `net.neoforged/bus` in the same Gradle cache. Confirm which version the project uses first.

The Gradle cache also holds other NeoForge versions, so always match `neo_version` exactly. Read without extracting: `unzip -l <jar>` to find a class and `unzip -p <jar> <path>` to print it. If a jar is missing, ask the owner to sync Gradle.

Do not use other wikis, forums, tutorials, videos, other mods, or search-result summaries. Do not present something from memory as fact.

### Handling the version gap

As of 2026-12-30, the newest documentation is for 26.1, and no blog post for 26.4 or 26.4.1 was found. Primers cover each step after that. For any question about an API or game behavior:

1. Fetch the relevant documentation page. Check the version it shows, since the unversioned URL moves when new docs are released.
2. Check every primer between that version and the project's version for changes to the topic. From 26.1, those are:
   - https://docs.neoforged.net/primer/docs/26.2/
   - https://docs.neoforged.net/primer/docs/26.3/
   - https://docs.neoforged.net/primer/docs/26.4/ (and its `changelog` page)
   - https://docs.neoforged.net/primer/docs/26.4.1/
3. Confirm the result against the source for the project's version. The primers describe themselves as non-exhaustive, so silence in a primer does not prove that nothing changed.
4. Combine them, and say what changed since the documentation page was written.

### Citing

- Link the exact page next to each claim it supports, with the version it covers, e.g. "(docs, 26.1)" or "(primer, 26.4)".
- For source code, give the full class name, the method or field, and the version, e.g. "(source, `net.minecraft.world.item.Item#useOn`, 26.4.1.7-beta)", so the owner can open it in the IDE. Quote only the lines that matter.
- Only cite pages you fetched and source you read in the current session.
- If the allowed sources do not answer the question, say so plainly. Do not fill the gap with a guess. Suggest how the owner could find out, such as a breakpoint or a small experiment.
- Label your own reasoning and design opinions as such. General Java and software design advice needs no citation.

## 3. How to help

- Start with the concept: what problem the system solves, how its parts fit together, and when each part runs. Assume strong Java knowledge and explain what is specific to Minecraft or NeoForge.
- Call out the things that commonly make modding hard where they apply: client/server sides, mod bus or game bus, registration timing, data-driven or code-driven features, and syncing and saving data.
- For a larger feature, agree on the architecture first: the classes and resources involved, what each is responsible for, and the order to build them in.
- When there are several reasonable designs, recommend one and explain the tradeoff.
- When debugging, explain the cause and how to find it, not just the fix.

## 4. Code samples

- Show samples in the terminal only, and name the file each one belongs in.
- Keep them focused on the point being explained. Do not write out a whole feature unless asked.
- Match the project's package, mod ID, and existing style.
- Point out any part that the sources do not confirm for the project's version. Samples are not compiled, so never claim that one has been tested.

## 5. Keeping the research notes

### After each discussion

Before ending a reply that researched something or settled a question, update section 6. Skip it when there is nothing new to record.

- Record what was asked, what the sources say (with links and versions), and what was concluded.
- Keep the owner's decisions separate from your recommendations. Record a decision only if the owner made it.
- Update the existing entry for a topic instead of adding a second one. Correct or remove conclusions that turn out to be wrong.
- Keep entries short. This file is loaded into every session, so record conclusions, not transcripts or long code samples.
- Tell the owner in one line what you recorded.

### Wrap-ups

Do a wrap-up when a feature or topic is finished, when the owner says they are done for now, and when starting work on a topic whose notes may be out of date.

1. Read the current code and compare it with the notes. The code shows what was actually built; do not assume that a suggested design was used.
2. Update each affected entry: its status, the classes and files it names, and any conclusion the code no longer matches.
3. If `minecraft_version` or `neo_version` changed, mark the affected entries as needing a recheck against the new primers.
4. If the code differs from a decision in the notes, ask the owner which one is right. Do not silently rewrite the decision.
5. Summarize what changed and list any open questions.

## 6. Research notes

Newest first. Notes are a starting point, not a source: fetch the linked page or read the class again before citing it.

Entry format:

```
### Topic
- Updated: YYYY-MM-DD, Minecraft / NeoForge version
- Status: exploring | decided | implemented | needs recheck
- Question:
- Findings: (with links and versions)
- Conclusion: (say whether it is the owner's decision or a recommendation)
- Code: (classes or files, once they exist)
- Open questions:
```

### Rename to DevTechnica
- Updated: 2026-12-31, Minecraft 26.4.1 / NeoForge 26.4.1.7-beta
- Status: decided, steps given, not done yet
- Question: What has to change to rename the mod and its package?
- Findings: `mod_id` in `gradle.properties` must match the `@Mod` constant, here `ModConstants.MOD_ID`. `neoforge.mods.toml` and the jar name take their values from `gradle.properties`. The ID is also in the `assets/cjwilktest` folder, `bronze.json`, `MaterialConfig.DEFAULT_SOURCE`, and `run/config`.
- Conclusion: Owner's decision: the name is DevTechnica and the base package is `io.github.jacobwilkus.devtechnica.core`. Recommendation: mod ID `devtechnica`, main class `DevTechnica`, Maven group `io.github.jacobwilkus.devtechnica`. Existing worlds lose the old items, so rename before making worlds that matter.
- Code: once this is done, replace `cjwilktest` and the old package names in the notes below.
- Open questions: none

### Material system (JSON materials, parts, composition, process rules)
- Updated: 2026-12-30, Minecraft 26.4.1 / NeoForge 26.4.1.7-beta
- Status: exploring (design proposed, owner has not approved it)
- Question: How can JSON define materials, their parts, and their chemical makeup so that future machines can use them and individual processes can be allowed or blocked?
- Findings:
  - Items, blocks, and fluids can only be registered during startup. Registries are frozen right after the register events and before normal configs load (source, `RegistryManager#postRegisterEvents`, `CommonModLoader#begin`). Datapacks load later, with the world, so datapack JSON cannot add items.
  - `ModConfig.Type.STARTUP` warns that registration that differs between client and server can break connections (source, loader 13.0.5). The same risk applies to material JSON read at startup.
  - Data maps can attach to built-in and datapack registries, reload with `/reload`, and can sync ([docs, 26.1](https://docs.neoforged.net/docs/resources/server/datamaps/)).
  - Datapack registries are either world (syncable, loaded once) or reloadable (`/reload`, cannot sync) (source, `NewDatapackRegistryEvent`, `DatapackRegistryBuilder#networkCodec`). The docs' `DataPackRegistryEvent.NewRegistry` does not exist in this version.
  - `RecipeManager` is built before data maps are applied (source, `ReloadableServerResources#loadResources`), so recipes derived from a data map cannot be added to it in the same reload.
  - Fluids: one `Fluid` replaces the source/flowing pair ([primer, 26.4](https://docs.neoforged.net/primer/docs/26.4/)). `FluidType` from the [26.1 docs](https://docs.neoforged.net/docs/fluids/) is gone; see `Fluid.Properties` and `BaseFlowingFluid` (source).
- Conclusion:
  - Owner's decision: composition lives in the same startup JSON file as the material, not in a data map. Consequences: no `/reload`, no datapack overrides, contents are not synced or compared between client and server, and references must be stored as `ResourceKey<Material>` and validated after registration.
  - Recommendation, not yet decided: startup JSON fills a custom synced `material` registry. Process rules are allow/deny tags on it. Machines check normal recipes first, then recipes derived from composition.
  - A registry's `sync(true)` syncs numeric IDs, not the entries themselves ([docs, 26.1](https://docs.neoforged.net/docs/concepts/registries/); source, `RegistryBuilder#sync`). A data map's `synced(...)` does send its values (source, `DataMapType.Builder#synced`). The registry and the data map type each need registering in their own mod bus event.
  - Codecs: records use `RecordCodecBuilder`, with fields in constructor order ([docs, 26.1](https://docs.neoforged.net/docs/datastorage/codecs)). `Registry#holderByNameCodec` reads an ID and fails if the entry is not registered (source). `ModMaterials` and `MaterialComposition` refer to each other in static fields, so the material codec should be wrapped in `Codec.lazyInitialized` to avoid a null codec during class loading. Use a lambda there: `REGISTRY::holderByNameCodec` reads `REGISTRY` immediately, so it is not lazy.
  - `holderByNameCodec` cannot be used while reading startup JSON, because the material registry is still empty then. `ResourceKey.codec(KEY)` stores the name without a lookup (source).
  - Loader: `JarContents#visitContent(folder, visitor)` walks a folder in the mod jar or dev build and does nothing if it is missing (source, loader 13.0.5). `DeferredRegister.create(Registry, String)`, used in the 26.1 docs, is deprecated for removal since 26.4; use the `ResourceKey` version (source). Recommendation: take the material ID from the filename, and check references in `FMLCommonSetupEvent`.
- Code: `material/MaterialFactory` (registry key, registry, JSON loader, event registration, reference check), `material/Material` and `material/MaterialComposition` (codecs written, composition is optional and uses `ResourceKey`). `TestMod` calls `MaterialFactory.init`. Test files: `materials/bronze.json`, `copper.json`, `tin.json`. The leading `/` bug in `load` is fixed in the code.
- Colors: a constant tint multiplies the grayscale texture, so pick colors slightly brighter than the target. Suggested: copper `#FF8F63` (vanilla ingot midtone `#E77C56`, adjusted), tin `#BCD3E6` (the owner's choice from three bluer options), lighter bronze `#E0964A`, iron `#D8D4D0`, gold `#FFE14D`, silver `#EEF6FF`, lead `#716C94`. The color is written into each generated `items/*.json`, so rerun `runData` after changing one. Grayscale textures are made outside the project for the owner to copy in. `plate` and `gear` are original. `rod` and `nugget` are now grayscale conversions of the vanilla stick and gold nugget at the owner's request, so replace those before publishing too (made 2026-12-31 for the owner to copy in; the matching `MaterialForm` entries are in the code). Vanilla already has copper, iron, and gold nuggets, so those belong in `existing`. NeoForge ships `c:nuggets` and `c:rods` but no `c:gears` (source, `Tags.Items`). At the owner's request, `ingot` and `dust` are grayscale conversions of the vanilla iron ingot and glowstone dust, so replace them with original art before publishing the mod.
- Forms (ingot, dust, plate): the owner has implemented this as `material/MaterialForm`. A Java enum implementing `StringRepresentable`, read with `StringRepresentable.fromEnum` (source). The enum name picks a shared grayscale texture, and each material's color is applied with a `minecraft:constant` tint ([docs, 26.1](https://docs.neoforged.net/docs/resources/client/models/items)). Models come from datagen ([docs, 26.1](https://docs.neoforged.net/docs/resources/client/models/datagen)). In 26.4.1 the `ModelProvider` constructor takes only `PackOutput`, not the mod ID shown in the docs (source). The docs' `event.createProvider(...)` is now `event.addProvider(...)` (source, `PackGatherer`).
- Item names: generated with `LanguageProvider`, which writes `assets/<modid>/lang/en_us.json` ([docs, 26.1](https://docs.neoforged.net/docs/resources/client/i18n)). In 26.4.1 its constructor is `(PackOutput, locale)`, without the mod ID shown in the docs (source). Recommendation: one name pattern per form in `MaterialForm`, such as `%s Ingot`. Implemented in `client/MaterialNameProvider`. Models, tints, and items are implemented and `runData` has produced their files.
- Creative tab: the owner wants one tab, "Test Mod Materials", holding all material items. Register it with a `DeferredRegister<CreativeModeTab>` ([docs, 26.1](https://docs.neoforged.net/docs/items/)). NeoForge adds `displayItems(Collection)` for `DeferredRegister#getEntries()` (source, `CreativeModeTab.Builder`). Implemented in `tab/CreativeTabFactory`, titled "Test Mod: Materials". The icon is a `Supplier<ItemStack>`, and the title translation uses `CreativeTabFactory.titleKey`. General rule: never call `get()` on a deferred item until registration has finished.
- Existing items and tags (in the code on 2026-12-31: `existing`, `Part.generated`, `MaterialForm#tag`, `client/MaterialTagProvider`). `runData` has generated the tags:
  - Tags do the ore dictionary's job. Shared tags use the `c` namespace, with a folder per form, such as `c:ingots/iron` inside `c:ingots` ([docs, 26.1](https://docs.neoforged.net/docs/resources/server/tags)). NeoForge ships `c:ingots` and `c:dusts` but no `c:plates` (source, `Tags.Items`).
  - Recommendation: an optional `existing` map in the material JSON, form to item ID, read as `ResourceKey<Item>`. `Part` gains `id` and `generated`; model and name providers skip parts that are not generated. `existing` says which item to output, and tags say what to accept as input. Tags are derived from form and material ID, so they need no JSON field.
  - A missing `existing` item fails in `validate`, so items from another mod need that mod as a required dependency.
  - Tag datagen: extend `ItemTagsProvider(PackOutput, CompletableFuture<HolderLookup.Provider>)` and add `ResourceKey`s, using `DeferredItem#key()` (source). The docs' mod ID argument and `IntrinsicHolderTagsProvider` are gone since 26.2 ([primer, 26.2](https://docs.neoforged.net/primer/docs/26.2/)).
- External material sources (2026-12-31, step 1 is in the code as `MaterialConfig` and `MaterialLoader`; `disabled_materials` is not):
  - Owner's decision: materials load from the mod's own files plus a configurable list of sources in a NeoForge config file, so players and pack makers can add them. The goal is for everything in the mod to be configurable, including the built-in materials.
  - A `STARTUP` config is read as soon as it is registered, so it can be used in the mod constructor (source, `ConfigTracker#registerConfig`, loader 13.0.5). Other types load too late. The [docs, 26.1](https://docs.neoforged.net/docs/misc/config) advise against `STARTUP` for content, because it is not synced.
  - `JarContents.ofPath(Path)` opens a folder or a zip/jar and throws if it is missing (source, loader 13.0.5).
  - A client missing entries that the server has is disconnected; entries missing from a local save are deleted on the next save (source, `RegistryManager#applySnapshot`).
  - `runData` output only covers the mod's own materials. External ones need models, names, and tags at runtime.
  - Recommendation: `MaterialConfig` (spec) and `MaterialLoader` (all reading); later sources replace earlier ones by ID; bad or missing sources stop the game; skip external sources during datagen (`DatagenModLoader.isRunningDataGen()`). To make the defaults configurable: `built-in` is an entry in the source list, plus a `disabled_materials` list. An override replaces the whole material, with no merging. Forms are moving to JSON, see the next entry. Step 2 (in the code; the log of 2026-12-31 12:45 shows both packs loading in game): `MaterialPack` extends NeoForge's `EmptyPackResources` and is added through `AddPackFindersEvent` on the mod bus. It serves item definitions, `en_us` names, and tags from `PARTS`.
  - Owner's decisions: the runtime pack covers every material, and external sources can replace built-in ones.
  - The pack is required and at `Pack.Position.BOTTOM`, so user packs can override it (source, `PackRepository#rebuildSelected`). Datagen should load no materials and make only the form models and the tab title.
- Configurable forms (2026-12-31, in the code, not yet run in game; replaces the enum described under Forms). The assistant applied these edits at the owner's request, as a one-off exception to section 1:
  - Owner's decision: forms become configurable.
  - Recommendation: `MaterialForm` is a record, not an interface, because forms differ only in data. It has two codecs: `fileCodec(id)` reads a form file (`name`, `tag`, optional `texture`), and `CODEC` looks up an ID in `MaterialFactory.FORMS`. Forms must load before materials.
  - Each source has a `materials` folder and a `forms` folder, so the default source is `cjwilktest`. `MaterialLoader` is generic. `MaterialPack` also builds the form models, so `MaterialModelProvider` and its generated models were deleted. Built-in forms are in `src/main/resources/forms`.
  - Textures for new forms must come from a resource pack for now.
- Open questions: Should sources be able to supply textures themselves? Are molten fluids placeable in the world?

### Documentation coverage for this version
- Updated: 2026-12-30, Minecraft 26.4.1 / NeoForge 26.4.1.7-beta
- Status: decided
- Question: Which official sources cover the project's version?
- Findings: The newest [documentation](https://docs.neoforged.net/docs/gettingstarted/) is for 26.1. The newest release post found on the [blog](https://neoforged.net/news/) is also for [26.1](https://neoforged.net/news/26.1release/). The [primers](https://docs.neoforged.net/primer/docs/) cover 26.2, 26.3, 26.4, and 26.4.1, and describe themselves as non-exhaustive.
  The source jars for 26.4.1.7-beta are available locally for both Minecraft and NeoForge.
- Conclusion: Owner's decision: the source code has the same standing as the documentation. Use the documentation's recommended examples first, and go straight to the source when there are none. For version gaps, start from the 26.1 documentation, check each later primer, and confirm against the source (section 2).
- Open questions: none
