# Testing Matrix

## Unit tests

- [x] `MinecraftVersion.parse("1.18")`
- [x] `MinecraftVersion.parse("1.18.2")`
- [x] `MinecraftVersion.parse("1.20.6")`
- [x] `MinecraftVersion.parse("1.21.11")`
- [x] `MinecraftVersion.parse("26.1")`
- [x] `MinecraftVersion.parse("26.1.2")`
- [x] `MinecraftVersion.parse("26.2-experimental")`
- [x] `1.18.2 -> MC_1_18`
- [x] `1.19.4 -> MC_1_19`
- [x] `1.20.1 -> MC_1_20_LEGACY`
- [x] `1.20.4 -> MC_1_20_LEGACY`
- [x] `1.20.6 -> MC_1_20_MODERN`
- [x] `1.21.11 -> MC_1_21`
- [x] `26.1.2 -> MC_26_PLUS`
- [x] `26.2 -> MC_26_PLUS`
- [x] versions below `1.18.2` and year-based majors after `26.x` are rejected
- [x] malformed/overflowing versions are rejected
- [x] diagnostics explain only disabled features

## Integration checklist

- [x] Build Maven clean package
- [ ] Load McVersion on Paper/Spigot 1.18.2
- [ ] Load McVersion on Paper/Spigot 1.19.4
- [ ] Load McVersion on Paper 1.20.1
- [ ] Load McVersion on Paper 1.20.6
- [ ] Load McVersion on Paper 1.21.11
- [ ] Load McVersion on Paper/Folia 26.1.x
- [ ] Load McVersion on Paper 26.2
- [ ] McVersion logs correct family
- [ ] ServicesManager register succeeds
- [ ] SchedulerBridge runs task
- [ ] ItemBridge set/get custom data
- [ ] EntityBridge basic methods do not crash
- [ ] Missing feature log is clear
