# Voltaje: Jurásico: los datos, el laboratorio, las vallas, el comedero y la puerta
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
fill -20 -60 -8 70 -57 44 air
fill -20 -56 -8 70 -53 44 air
fill -20 -52 -8 70 -49 44 air
fill -20 -48 -8 70 -45 44 air
fill -20 -44 -8 70 -41 44 air
execute store result score cr prueba run voltaje_jurasico revisar
execute if score cr prueba matches 0 run say OK Jurásico: recetas, cofres, fósiles y estructuras completos
execute unless score cr prueba matches 0 run say FALLO Jurásico: recetas, cofres, fósiles y estructuras completos
execute positioned 0 -60 30 store result score cr prueba run voltaje_jurasico probar
execute if score cr prueba matches 0 run say OK Jurásico: dardos, doma, silla, huevos, hambre y rifle
execute unless score cr prueba matches 0 run say FALLO Jurásico: dardos, doma, silla, huevos, hambre y rifle
setblock -10 -60 0 voltaje_jurasico:limpiadora_fosiles[facing=north]{Energy:200000,Items:{Size:7,Items:[{Slot:0,id:"voltaje_jurasico:ambar",count:2}]}}
setblock -7 -60 0 voltaje_jurasico:secuenciador_adn[facing=north]{Energy:300000,Especie:"raptor",Genoma:60,Items:{Size:4,Items:[{Slot:0,id:"voltaje_jurasico:adn_dino",count:1,components:{"voltaje_jurasico:especie":"raptor","voltaje_jurasico:genoma":45}},{Slot:2,id:"minecraft:egg",count:1}]}}
setblock -2 -60 0 voltaje_jurasico:incubadora_dinos[facing=south]{Energy:300000,Calor:100,Lleva:[I;4700,0,0],Items:{Size:3,Items:[{Slot:0,id:"voltaje_jurasico:huevo_dino",count:1,components:{"voltaje_jurasico:especie":"estegosaurio","voltaje_jurasico:tono":2}},{Slot:1,id:"voltaje_jurasico:huevo_dino",count:1,components:{"voltaje_jurasico:especie":"trex","voltaje_jurasico:tono":0}}]}}
execute if block -2 -58 0 voltaje:pieza_gigante run say OK la incubadora ocupa tres bloques de alto
execute unless block -2 -58 0 voltaje:pieza_gigante run say FALLO la incubadora ocupa tres bloques de alto
setblock 8 -60 0 voltaje_jurasico:poste_contencion[parte=0]{Energy:30000}
setblock 8 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:30000}
setblock 16 -60 0 voltaje_jurasico:poste_contencion[parte=0]{Energy:30000}
setblock 16 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:30000}
setblock 40 -60 0 voltaje_jurasico:poste_contencion[parte=0]{Energy:0}
setblock 40 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:0}
setblock 48 -60 0 voltaje_jurasico:poste_contencion[parte=0]{Energy:0}
setblock 48 -60 8 voltaje_jurasico:poste_contencion[parte=0]{Energy:0}
execute if block 8 -56 0 voltaje_jurasico:poste_contencion[parte=4] run say OK el poste mide cinco bloques
execute unless block 8 -56 0 voltaje_jurasico:poste_contencion[parte=4] run say FALLO el poste mide cinco bloques
schedule function prueba:jurasico_suelta 3s
schedule function prueba:jurasico_mirar 17s
schedule function prueba:jurasico_fuga 40s
