# Changelog

## 2.0.0

- Now for Minecraft 26.3, 26.1.2, 1.21.1 and 1.20.1 (Fabric and NeoForge, Forge on 1.20.1), rebuilt on the new mod template.
- Every tweak works on every version again: the fog toggle, font shadows toggle and True Darkness had been switched off on newer versions.
- Needs no other mod. Forge Config API Port, Fabric API and TxniLib are no longer used; the settings file is still `config/sodiumextras-client.toml` with the same entries, so existing settings carry over.
- The settings pages are shown through Sodium Options API 2.0 when it is installed (optional). Without it the tweaks still work from the settings file.
- On Minecraft 26.3 the borderless fullscreen option switches the game's own borderless mode, which is new in that version.
- Removed two settings that did nothing any more: `hideJREI` and `chunkFadeSpeed`.
- The mod id is now `sodium_extras`: official Sodium marks the old id as incompatible.
