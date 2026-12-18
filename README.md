# Stretchy Leash (UNOFFICIAL)

Minecraft 1.21.1, NeoForge 21.1.268, Java 21. This is an unofficial alpha port.

## Port notes and attribution

Unofficial AI-assisted port of Estecka's Stretchy Leash 2.1.2 (MIT).
Original source: https://github.com/Estecka/mc-Stretchy-Leash/tree/29f158fa3c283004848dc3e7dbd63aa68a929dcf
Upstream artifact: https://modrinth.com/mod/stretchy-leash/version/B1M87VaN
Both original MIT notices included; no original icon, images, Fabric UI or
extra sounds distributed. Native sounds only.
Minecraft 1.21.1 / NeoForge 21.1.268 / Java 21. Keeps a default grace counter
of 35 (break on the 36th continuous tick over 10 blocks), a pull multiplier
of 2 and minimum while leashed of 1-block step. Native resets and drops apply.
Profile settings: config/stretchy-leash.toml. Operator permission 3 can use
/stretchy-leash config <key> [value]. Bounds: grace 0..1200 ticks, distance
0..128 blocks, pull 0..16 multiplier, step 0..4 blocks. No automatic import
of prior Fabric properties and no optional Cloth/Mod Menu GUI.

## AI assistance

AI tools assisted with the compatibility port and release documentation.
