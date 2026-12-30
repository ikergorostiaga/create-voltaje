execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
gamerule doMobSpawning false
gamerule doDaylightCycle false
gamerule doWeatherCycle false
gamerule sendCommandFeedback false
gamerule announceAdvancements false
gamerule doMobLoot false
gamerule mobGriefing false
difficulty normal
time set 3000
forceload add -96 -48 111 95
place template voltaje_jurasico:parque_abandonado -20 -62 40
place template voltaje_jurasico:yacimiento 56 -63 40
place feature minecraft:jungle_tree -24 -60 30
place feature minecraft:mega_jungle_tree -10 -60 32
place feature minecraft:jungle_tree 2 -60 30
place feature minecraft:mega_jungle_tree 14 -60 33
place feature minecraft:jungle_tree 26 -60 31
place feature minecraft:jungle_bush -16 -60 28
place feature minecraft:jungle_bush 8 -60 28
place feature minecraft:jungle_tree 34 -60 29
fill 60 -61 0 90 -51 26 glass outline
fill 61 -60 1 89 -51 25 water
fill 61 -61 1 89 -61 25 sand
setblock -60 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:40000}
setblock -52 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:40000}
setblock -60 -60 16 voltaje_jurasico:poste_contencion[parte=0]{Energy:40000}
setblock -52 -60 16 voltaje_jurasico:poste_contencion[parte=0]{Energy:40000}
setblock -44 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:40000}
setblock -44 -60 16 voltaje_jurasico:poste_contencion[parte=0]{Energy:40000}
fill -52 -60 -20 -36 -54 -8 smooth_quartz outline
fill -51 -60 -20 -37 -55 -9 air
fill -52 -61 -20 -36 -61 -8 polished_andesite
fill -48 -54 -16 -40 -54 -12 sea_lantern
setblock -48 -60 -10 voltaje_jurasico:limpiadora_fosiles[facing=north]{Energy:200000,Items:{Size:7,Items:[{Slot:0,id:"voltaje_jurasico:fosil",count:64}]}}
setblock -46 -60 -10 voltaje_jurasico:secuenciador_adn[facing=north]{Energy:300000,Especie:"raptor",Genoma:58,Relleno:12,Items:{Size:4,Items:[{Slot:0,id:"voltaje_jurasico:adn_dino",count:1,components:{"voltaje_jurasico:especie":"raptor","voltaje_jurasico:genoma":10}},{Slot:2,id:"minecraft:egg",count:16}]}}
setblock -42 -60 -11 voltaje_jurasico:incubadora_dinos[facing=north]{Energy:300000,Calor:100,Lleva:[I;2400,300,3900],Items:{Size:3,Items:[{Slot:0,id:"voltaje_jurasico:huevo_dino",count:1,components:{"voltaje_jurasico:especie":"trex","voltaje_jurasico:tono":0}},{Slot:1,id:"voltaje_jurasico:huevo_dino",count:1,components:{"voltaje_jurasico:especie":"triceratops","voltaje_jurasico:tono":1}},{Slot:2,id:"voltaje_jurasico:huevo_dino",count:1,components:{"voltaje_jurasico:especie":"mosasaurio","voltaje_jurasico:tono":0}}]}}
setblock -38 -60 -10 voltaje_jurasico:comedero_dinos[facing=north]{Items:[{Slot:0b,id:"minecraft:hay_block",count:16},{Slot:1b,id:"minecraft:beef",count:16},{Slot:2b,id:"minecraft:cod",count:16}]}
setblock -70 -60 30 voltaje_jurasico:puerta_parque[facing=north]{Energy:40000,Nombre:"MUNDO PERDIDO"}
schedule function escena:montado 6s
