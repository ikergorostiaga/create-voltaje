execute in voltaje_espacio:orbita run data get entity @e[tag=corb,type=voltaje_espacio:cohete_lunar,limit=1] Pos
execute in voltaje_espacio:orbita if entity @e[tag=corb,type=voltaje_espacio:cohete_lunar,x=-2,y=126,z=-17,dx=5,dy=3,dz=6,nbt={Estado:0}] run say OK el cohete se posa en la estación
execute in voltaje_espacio:orbita unless entity @e[tag=corb,type=voltaje_espacio:cohete_lunar,x=-2,y=126,z=-17,dx=5,dy=3,dz=6,nbt={Estado:0}] run say FALLO el cohete se posa en la estación
execute store result score #q prueba run data get entity @e[tag=corb,type=voltaje_espacio:cohete_lunar,limit=1] Gasolina
execute as @e[tag=corb,type=voltaje_espacio:cohete_lunar] run data get entity @s Gasolina
execute if score #q prueba matches 9500.. run say OK y a la órbita se gasta poco
execute unless score #q prueba matches 9500.. run say FALLO y a la órbita se gasta poco
execute in voltaje_espacio:orbita if block 0 126 -14 voltaje:plataforma_lanzamiento[formado=true] run say OK la plataforma de la estación está entera
execute in voltaje_espacio:orbita unless block 0 126 -14 voltaje:plataforma_lanzamiento[formado=true] run say FALLO la plataforma de la estación está entera
execute in voltaje_espacio:orbita if block 0 128 7 voltaje_espacio:puerto_acoplamiento[facing=south] run say OK el núcleo está en su sitio
execute in voltaje_espacio:orbita unless block 0 128 7 voltaje_espacio:puerto_acoplamiento[facing=south] run say FALLO el núcleo está en su sitio
execute in voltaje_espacio:orbita if block 5 135 1 voltaje:panel_solar_gigante_parte run say OK con sus paneles solares
execute in voltaje_espacio:orbita unless block 5 135 1 voltaje:panel_solar_gigante_parte run say FALLO con sus paneles solares
execute in voltaje_espacio:orbita if block 2 126 5 voltaje_espacio:generador_oxigeno[activa=true] run say OK los generadores de oxígeno funcionan
execute in voltaje_espacio:orbita unless block 2 126 5 voltaje_espacio:generador_oxigeno[activa=true] run say FALLO los generadores de oxígeno funcionan
execute in voltaje_espacio:orbita if data block 2 126 5 {Cerrada:1b} run say OK y el núcleo está bien cerrado
execute in voltaje_espacio:orbita unless data block 2 126 5 {Cerrada:1b} run say FALLO y el núcleo está bien cerrado
execute in voltaje_espacio:orbita run summon armor_stand 0 128.2 3 {Tags:["luna","flota"]}
execute in voltaje_espacio:orbita run setblock 2 128 1 dispenser[facing=east]{Items:[{Slot:0,id:"voltaje_espacio:modulo_invernadero",count:1}]}
execute in voltaje_espacio:orbita run setblock 1 128 1 redstone_block
execute in voltaje_espacio:orbita run setblock 0 128 6 dispenser[facing=south]{Items:[{Slot:0,id:"voltaje_espacio:modulo_nudo",count:1}]}
execute in voltaje_espacio:orbita run setblock 0 128 5 redstone_block
execute in voltaje_espacio:orbita run setblock -2 128 1 dispenser[facing=west]{Items:[{Slot:0,id:"voltaje_espacio:modulo_atraque",count:1}]}
execute in voltaje_espacio:orbita run setblock -1 128 1 redstone_block
schedule function prueba:orbita_modulos 6s
