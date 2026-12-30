execute if block 12 -58 0 voltaje_jurasico:cable_valla[axis=x,viva=true] run say OK los cables se tienden solos entre los postes, con corriente
execute unless block 12 -58 0 voltaje_jurasico:cable_valla[axis=x,viva=true] run say FALLO los cables se tienden solos entre los postes, con corriente
execute if block 16 -58 4 voltaje_jurasico:cable_valla[axis=z,viva=true] run say OK y hacia los dos lados
execute unless block 16 -58 4 voltaje_jurasico:cable_valla[axis=z,viva=true] run say FALLO y hacia los dos lados
execute if block 44 -58 0 voltaje_jurasico:cable_valla[viva=false] run say OK sin energía, la valla está muerta
execute unless block 44 -58 0 voltaje_jurasico:cable_valla[viva=false] run say FALLO sin energía, la valla está muerta
summon voltaje_jurasico:raptor 12.5 -60 4.5 {Tags:["j1"],Crecido:100,Saciado:60,PersistenceRequired:1b}
summon voltaje_jurasico:trex 44.5 -60 4.5 {Tags:["j2"],Crecido:100,Saciado:12,PersistenceRequired:1b}
fill 22 -60 0 32 -57 8 glass outline
fill 23 -60 1 31 -57 7 air
setblock 24 -60 4 voltaje_jurasico:comedero_dinos[facing=south]{Items:[{Slot:0b,id:"minecraft:hay_block",count:16}]}
summon voltaje_jurasico:triceratops 29.5 -60 4.5 {Tags:["j3"],Crecido:100,Saciado:20,PersistenceRequired:1b}
fill 22 -60 14 34 -57 24 glass outline
fill 23 -60 15 33 -57 23 air
summon voltaje_jurasico:raptor 25.5 -60 19.5 {Tags:["j4"],Crecido:100,Saciado:20,PersistenceRequired:1b}
summon cow 31.5 -60 19.5 {Tags:["vaca"],PersistenceRequired:1b}
setblock 0 -60 24 voltaje_jurasico:puerta_parque[facing=south]{Energy:40000}
execute store result score cr prueba run voltaje_jurasico arreglar 8 -60 0
execute if score cr prueba matches 0 run say OK no se gasta cadena si no hay nada roto
execute unless score cr prueba matches 0 run say FALLO no se gasta cadena si no hay nada roto
