clear @a
setblock 310 -60 3 voltaje:base_constructora[facing=north]
setblock 311 -60 3 voltaje:bateria_creativa
setblock 309 -60 3 chest[facing=south]{Items:[{Slot:0b,id:"minecraft:white_terracotta",count:64},{Slot:1b,id:"minecraft:spruce_planks",count:49},{Slot:2b,id:"minecraft:glass_pane",count:12},{Slot:3b,id:"minecraft:deepslate_tile_stairs",count:20}]}
voltaje_plano 289 -60 -9 299 -48 1 310 -60 3
tp @a 303.5 -54 17.5 180 10
say ESCENA 297
schedule function escena:e298 14s
