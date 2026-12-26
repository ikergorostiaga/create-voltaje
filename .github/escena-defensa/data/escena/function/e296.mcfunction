clear @a
gamemode creative @a
tp @a 303.5 -54 17.5 170 12
setblock 303 -55 17 barrier
fill 288 -60 -12 318 -44 14 air
fill 290 -60 -8 298 -60 0 stone_bricks
fill 291 -60 -7 297 -60 -1 spruce_planks
fill 290 -59 -8 298 -56 -8 white_terracotta
fill 290 -59 0 298 -56 0 white_terracotta
fill 290 -59 -8 290 -56 0 white_terracotta
fill 298 -59 -8 298 -56 0 white_terracotta
fill 290 -60 -8 290 -56 -8 stripped_dark_oak_log
fill 290 -60 0 290 -56 0 stripped_dark_oak_log
fill 298 -60 -8 298 -56 -8 stripped_dark_oak_log
fill 298 -60 0 298 -56 0 stripped_dark_oak_log
fill 290 -56 0 298 -56 0 dark_oak_log[axis=x]
fill 290 -56 -8 298 -56 -8 dark_oak_log[axis=x]
fill 290 -56 -8 290 -56 0 dark_oak_log[axis=z]
fill 298 -56 -8 298 -56 0 dark_oak_log[axis=z]
fill 292 -58 0 292 -57 0 glass_pane[east=true,west=true]
fill 296 -58 0 296 -57 0 glass_pane[east=true,west=true]
fill 292 -58 -8 292 -57 -8 glass_pane[east=true,west=true]
fill 296 -58 -8 296 -57 -8 glass_pane[east=true,west=true]
fill 290 -58 -6 290 -57 -6 glass_pane[north=true,south=true]
fill 290 -58 -4 290 -57 -4 glass_pane[north=true,south=true]
fill 290 -58 -2 290 -57 -2 glass_pane[north=true,south=true]
fill 298 -58 -6 298 -57 -6 glass_pane[north=true,south=true]
fill 298 -58 -4 298 -57 -4 glass_pane[north=true,south=true]
fill 298 -58 -2 298 -57 -2 glass_pane[north=true,south=true]
setblock 294 -59 0 dark_oak_door[facing=north,half=lower]
setblock 294 -58 0 dark_oak_door[facing=north,half=upper]
fill 289 -56 -9 289 -56 1 deepslate_tile_stairs[facing=east]
fill 299 -56 -9 299 -56 1 deepslate_tile_stairs[facing=west]
fill 290 -55 -9 290 -55 1 deepslate_tile_stairs[facing=east]
fill 298 -55 -9 298 -55 1 deepslate_tile_stairs[facing=west]
fill 291 -55 0 297 -55 0 white_terracotta
fill 291 -55 -8 297 -55 -8 white_terracotta
fill 291 -54 -9 291 -54 1 deepslate_tile_stairs[facing=east]
fill 297 -54 -9 297 -54 1 deepslate_tile_stairs[facing=west]
fill 292 -54 0 296 -54 0 white_terracotta
fill 292 -54 -8 296 -54 -8 white_terracotta
fill 292 -53 -9 292 -53 1 deepslate_tile_stairs[facing=east]
fill 296 -53 -9 296 -53 1 deepslate_tile_stairs[facing=west]
fill 293 -53 0 295 -53 0 white_terracotta
fill 293 -53 -8 295 -53 -8 white_terracotta
fill 293 -52 -9 293 -52 1 deepslate_tile_stairs[facing=east]
fill 295 -52 -9 295 -52 1 deepslate_tile_stairs[facing=west]
fill 294 -52 0 294 -52 0 white_terracotta
fill 294 -52 -8 294 -52 -8 white_terracotta
fill 294 -51 -9 294 -51 1 deepslate_tile_slab
fill 296 -55 -6 296 -49 -6 bricks
setblock 296 -48 -6 campfire
setblock 294 -54 0 glass
setblock 293 -57 1 wall_torch[facing=south]
setblock 295 -57 1 wall_torch[facing=south]
setblock 292 -59 -7 bookshelf
setblock 293 -59 -7 crafting_table
setblock 296 -59 -7 chest
setblock 294 -56 -4 dark_oak_planks
setblock 294 -57 -4 lantern[hanging=true]
fill 292 -60 1 296 -60 1 air
setblock 292 -60 1 flowering_azalea_leaves[persistent=true]
setblock 296 -60 1 flowering_azalea_leaves[persistent=true]
item replace entity @a weapon.mainhand with voltaje:plano_construccion[voltaje:punto={dimension:"minecraft:overworld",pos:[I;289,-60,-9]},voltaje:objetivo={dimension:"minecraft:overworld",pos:[I;299,-48,1]}]
say ESCENA 296
schedule function escena:e297 14s
