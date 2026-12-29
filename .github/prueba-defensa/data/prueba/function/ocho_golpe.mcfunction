$data merge block $(x) $(y) $(z) {Escudo:0f,Vida:15f}
$summon tnt $(x) $(y) $(z) {fuse:2}
$execute positioned $(x) $(y) $(z) run tp @e[type=tnt,distance=..3] ~0.5 ~2.2 ~0.5
