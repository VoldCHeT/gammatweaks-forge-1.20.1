# Gamma Tweaks — Forge 1.20.1 port (community)

Community backport of [Gamma Tweaks](https://github.com/smallinger/gamma-tweaks) `v1.21.1-1.0.0` by Smallinger to **Minecraft 1.20.1 / Forge**. MIT-licensed (same as upstream).

## Current release

- **Version:** `1.0.0`
- **Minecraft:** 1.20.1
- **Loader:** Forge `47.3.12+` (any 47.x should work)
- **Java:** 17 (runtime and build)
- **Tested with:** [Embeddium](https://www.curseforge.com/minecraft/mc-mods/embeddium) 0.3.x (Sodium fork for Forge). Night vision, gamma, dynamic gamma all working.

## Install (users)

Drop **one** of the built jars in your `mods/` folder:

- `gammatweaks-1.20.1-1.0.0-all.jar` — **recommended**. [MixinExtras](https://github.com/LlamaLad7/MixinExtras) 0.3.6 bundled via jarJar; no extra dependency.
- `gammatweaks-1.20.1-1.0.0.jar` — plain jar. Requires the [MixinExtras](https://www.curseforge.com/minecraft/mc-mods/mixinextras) mod installed separately.

Runs on Minecraft 1.20.1 with Forge 47.3.x.

### Keybinds

| Key | Action |
|---|---|
| `G` | Toggle gamma |
| `↑` / `↓` | Increase / decrease gamma |
| `H` | Toggle night vision |
| `→` / `←` | Increase / decrease night vision |

### Commands

`/gamma`, `/gamma set <value>`, `/gamma toggle`, `/gamma min`, `/gamma max`, `/gamma dynamic`, and equivalents under `/nightvision`. See the [original mod page](https://www.curseforge.com/minecraft/mc-mods/gamma-tweaks) for the full command reference — they are identical.

## Build from source

Requires **JDK 17** as the Gradle daemon runtime. Newer JDKs (21, 23) will fail because ForgeGradle 5 is not compatible with them.

1. Install JDK 17 — [Eclipse Temurin 17](https://adoptium.net/temurin/releases/?version=17&os=windows&arch=x64&package=jdk) or equivalent.
2. Point `JAVA_HOME` at it. On Windows PowerShell for a single session:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot"
   $env:PATH      = "$env:JAVA_HOME\bin;$env:PATH"
   java -version   # should print 17.x
   ```
3. Build:
   ```powershell
   .\gradlew.bat build
   ```
   First run downloads ~1 GB of MC + Forge deps and takes 10–20 min. Subsequent builds are seconds.

Output lands in `build\libs\`.

## What changed from upstream (NeoForge 1.21.1)

### Loader API rewrites

| NeoForge 1.21 | Forge 1.20.1 |
|---|---|
| `net.neoforged.*` | `net.minecraftforge.*` |
| `NeoForge.EVENT_BUS` | `MinecraftForge.EVENT_BUS` |
| `@Mod(...)` constructor with `IEventBus, ModContainer` | no-arg constructor, `FMLJavaModLoadingContext.get().getModEventBus()` |
| `LevelTickEvent.Pre` | `TickEvent.LevelTickEvent` with `phase == START` |
| `ModConfigSpec` | `ForgeConfigSpec` |
| `Holder<MobEffect>` in APIs | bare `MobEffect` (Holder wrapping was introduced in 1.21) |
| `ResourceLocation.fromNamespaceAndPath(ns, path)` | `new ResourceLocation(ns, path)` |
| `MobEffectUtil.formatDuration(inst, f, tps)` — 3 args | `formatDuration(inst, f)` — 2 args |
| `MobEffect#shouldApplyEffectTickThisTick` | `MobEffect#isDurationEffectTick` (inverse semantics) |
| `Math.clamp` (Java 21) | `Mth.clamp` (Java 17) |
| `EventBusSubscriber.Bus.MOD/GAME` | `Mod.EventBusSubscriber.Bus.MOD/FORGE` |
| `MutableComponent#withColor(int)` | `component.setStyle(component.getStyle().withColor(TextColor.fromRgb(...)))` |
| MixinExtras `@WrapMethod` (0.4+) | rewritten to a cancellable `@Inject` (works with 0.3.6) |

### Behavioural differences

- **No in-game config screen.** Forge 1.20.1 has no built-in `ConfigurationScreen` equivalent, so it was dropped. Edit `config/gammatweaks-client.toml` directly.
- **Embeddium/Rubidium/Sodium compatibility fix.** Those mods bypass the vanilla `hasEffect(MobEffects.NIGHT_VISION)` invocation that our `@Redirect` hooks. To work around it, `StatusEffectManager.updateNightVision` also applies the *real* `MobEffects.NIGHT_VISION` effect to the player invisibly (`visible=false, showIcon=false`, duration `Integer.MAX_VALUE`) when our night vision is on. An ownership flag prevents us from stomping on a real potion / `/effect give` the player might already have.
- Iris → Oculus: the reflection-based Iris detection in `IrisIntegration` picks up [Oculus](https://www.curseforge.com/minecraft/mc-mods/oculus) too, since Oculus reuses the `net.irisshaders.iris.api.v0.IrisApi` package.

## Credits

- Original mod: [Smallinger](https://github.com/smallinger) — [smallinger/gamma-tweaks](https://github.com/smallinger/gamma-tweaks) (MIT).
- Textures under `assets/gammatweaks/textures/mob_effect/`: see the `LICENSE` file in that directory.

## License

MIT — same as upstream. See [LICENSE](LICENSE).
