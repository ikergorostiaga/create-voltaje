setblock 0 -60 1 redstone_block
# el número es la posición del núcleo (0, -60, 0) en un solo número
summon voltaje_defensa:taladrador 9 -60 0 {Tags:["taladro"],NeoForgeData:{"NucleoDefensa":4036L}}
summon voltaje_defensa:taladrador -9 -60 0 {Tags:["taladro_o"],NeoForgeData:{"NucleoDefensa":4036L}}
summon voltaje_defensa:taladrador 0 -60 9 {Tags:["taladro_s"],NeoForgeData:{"NucleoDefensa":4036L}}
summon voltaje_defensa:taladrador 0 -60 -9 {Tags:["taladro_n"],NeoForgeData:{"NucleoDefensa":4036L}}
schedule function prueba:taladro_mirar 26s
