# --- Voltaje: Espacio 0.5: la estación espacial y los selenitas
execute in overworld run fill 351 -60 351 353 -60 353 voltaje:suelo_plataforma
execute in overworld run setblock 352 -60 352 voltaje:plataforma_lanzamiento
summon voltaje_espacio:cohete_lunar 352.5 -59 352.5 {Tags:["luna","corb"],Gasolina:12000,Destino:3,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","corb"]}]}
execute in voltaje_espacio:orbita run summon armor_stand 45 5 -45 {Tags:["luna","caido"]}
execute in voltaje_espacio:luna run fill -50 200 -30 -34 214 -14 air
execute in voltaje_espacio:luna run fill -50 199 -30 -34 199 -14 voltaje_espacio:resina_alienigena
execute in voltaje_espacio:luna run setblock -42 200 -22 voltaje_espacio:capullo_real
execute in voltaje_espacio:luna run data merge block -42 200 -22 {Despierta:1}
execute in voltaje_espacio:luna run setblock -36 200 -16 voltaje_espacio:huevo_alienigena
execute in voltaje_espacio:luna run summon voltaje_espacio:selenita -48 200 -28 {Tags:["luna","selenita"]}
execute in voltaje_espacio:luna run summon voltaje_espacio:larva_selenita -46 200 -28 {Tags:["luna","larva"]}
execute in voltaje_espacio:luna run fill 6 34 -40 26 46 -20 air
execute in voltaje_espacio:luna run fill 6 30 -40 26 33 -20 voltaje_espacio:piedra_lunar
execute in voltaje_espacio:luna run place feature voltaje_espacio:nido_selenita 16 40 -30
execute in voltaje_espacio:luna store result score #q prueba run fill 6 30 -40 26 46 -20 minecraft:slime_block replace voltaje_espacio:resina_alienigena
execute if score #q prueba matches 20.. run say OK los nidos se forran de resina (NidoFeature)
execute unless score #q prueba matches 20.. run say FALLO los nidos se forran de resina (NidoFeature)
execute in voltaje_espacio:luna store success score #q prueba run place structure voltaje_espacio:crater_reina -40 100 40
execute if score #q prueba matches 1 run say OK se puede poner el cráter de la reina
execute unless score #q prueba matches 1 run say FALLO se puede poner el cráter de la reina
execute in voltaje_espacio:luna store success score #q prueba run locate structure voltaje_espacio:crater_reina
execute if score #q prueba matches 1 run say OK cerca hay un cráter de la reina
execute unless score #q prueba matches 1 run say FALLO cerca hay un cráter de la reina
execute in voltaje_espacio:luna store success score #q prueba run execute positioned 0 80 0 run locate biome voltaje_espacio:mar_lunar
execute if score #q prueba matches 1 run say OK se encuentra un mar de la Luna
execute unless score #q prueba matches 1 run say FALLO se encuentra un mar de la Luna
execute in voltaje_espacio:marte store success score #q prueba run execute positioned 0 80 0 run locate biome voltaje_espacio:volcan_marciano
execute if score #q prueba matches 1 run say OK se encuentra un volcán de Marte
execute unless score #q prueba matches 1 run say FALLO se encuentra un volcán de Marte
schedule function prueba:orbita_sale 1s
schedule function prueba:orbita_reina 9s
schedule function prueba:orbita_llega 42s
