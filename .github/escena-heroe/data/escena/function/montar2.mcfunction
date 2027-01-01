fill -14 -61 -9 14 -61 12 polished_andesite
fill -12 -61 -7 12 -61 8 light_gray_concrete
fill -3 -61 -3 3 -61 3 gray_concrete
fill -12 -61 8 12 -61 8 yellow_concrete
fill -13 -60 -8 13 -54 -8 gray_concrete
fill -13 -60 -8 -13 -54 8 gray_concrete
fill 13 -60 -8 13 -54 8 gray_concrete
fill -12 -60 -7 -12 -54 -7 polished_deepslate
fill -6 -60 -7 -6 -54 -7 polished_deepslate
fill 6 -60 -7 6 -54 -7 polished_deepslate
fill 12 -60 -7 12 -54 -7 polished_deepslate
fill -10 -55 -7 -7 -55 -7 sea_lantern
fill -2 -55 -7 1 -55 -7 sea_lantern
fill 7 -55 -7 10 -55 -7 sea_lantern
fill -13 -53 -8 13 -53 8 smooth_stone
fill -13 -54 -4 13 -54 -4 polished_deepslate
fill -13 -54 0 13 -54 0 polished_deepslate
fill -13 -54 4 13 -54 4 polished_deepslate
fill -13 -54 8 13 -54 8 polished_deepslate
fill -8 -54 -2 -7 -54 -2 sea_lantern
fill -8 -54 2 -7 -54 2 sea_lantern
fill -8 -54 6 -7 -54 6 sea_lantern
fill -1 -54 -2 0 -54 -2 sea_lantern
fill -1 -54 2 0 -54 2 sea_lantern
fill -1 -54 6 0 -54 6 sea_lantern
fill 6 -54 -2 7 -54 -2 sea_lantern
fill 6 -54 2 7 -54 2 sea_lantern
fill 6 -54 6 7 -54 6 sea_lantern
setblock 0 -60 0 voltaje_heroe:plataforma_montaje[facing=south]{Energia:2000000,Elegido:0,Acero:24,Traje0:{id:"voltaje_heroe:traje_clasico",count:1,components:{"voltaje:energia":1000000,"voltaje_heroe:chapa":260,"voltaje_heroe:modulos":15}},Traje1:{id:"voltaje_heroe:traje_chatarra",count:1,components:{"voltaje:energia":250000,"voltaje_heroe:chapa":60,"voltaje_heroe:modulos":1}}}
setblock -10 -60 -6 voltaje_heroe:vitrina_traje[facing=south,half=lower]{Traje:{id:"voltaje_heroe:traje_chatarra",count:1,components:{"voltaje:energia":250000,"voltaje_heroe:chapa":120,"voltaje_heroe:modulos":1}}}
setblock -10 -59 -6 voltaje_heroe:vitrina_traje[facing=south,half=upper]
setblock -8 -60 -6 voltaje_heroe:vitrina_traje[facing=south,half=lower]{Traje:{id:"voltaje_heroe:traje_clasico",count:1,components:{"voltaje:energia":1000000,"voltaje_heroe:chapa":260,"voltaje_heroe:modulos":15}}}
setblock -8 -59 -6 voltaje_heroe:vitrina_traje[facing=south,half=upper]
setblock -4 -60 -6 voltaje_heroe:vitrina_traje[facing=south,half=lower]{Traje:{id:"voltaje_heroe:traje_sombra",count:1,components:{"voltaje:energia":800000,"voltaje_heroe:chapa":180,"voltaje_heroe:modulos":7}}}
setblock -4 -59 -6 voltaje_heroe:vitrina_traje[facing=south,half=upper]
setblock 4 -60 -6 voltaje_heroe:vitrina_traje[facing=south,half=lower]{Traje:{id:"voltaje_heroe:traje_coloso",count:1,components:{"voltaje:energia":3000000,"voltaje_heroe:chapa":700,"voltaje_heroe:modulos":15}}}
setblock 4 -59 -6 voltaje_heroe:vitrina_traje[facing=south,half=upper]
setblock 8 -60 -3 voltaje_heroe:central_emergencias[facing=south]{Energia:60000,Encendida:0b,Ritmo:1,Resueltas:12,Espera:24000,Famosos:{iker:150,Marta:62,Leo:31}}
setblock -9 -60 11 voltaje_heroe:estatua_heroe[facing=south]{Postura:0,Modelo:1}
setblock -3 -60 11 voltaje_heroe:estatua_heroe[facing=south]{Postura:1,Modelo:2}
setblock 3 -60 11 voltaje_heroe:estatua_heroe[facing=south]{Postura:2,Modelo:3}
setblock 9 -60 11 voltaje_heroe:estatua_heroe[facing=south]{Postura:3,Modelo:0}
setblock 11 -60 -6 chest[facing=south]
setblock 10 -60 -6 smithing_table
setblock -11 -60 2 anvil[facing=east]
place feature minecraft:oak -22 -60 14
place feature minecraft:oak 22 -60 15
place feature minecraft:oak -20 -60 -10
place feature minecraft:oak 21 -60 -12
fill 36 -61 20 64 -61 62 grass_block
fill 40 -60 58 60 -53 58 stone_bricks
fill 42 -60 57 58 -55 57 hay_block
function escena:energia
