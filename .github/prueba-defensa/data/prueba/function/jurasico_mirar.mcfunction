execute if data block -10 -60 0 Items.Items[{id:"voltaje_jurasico:adn_dino"}] run say OK la limpiadora saca ADN del ámbar
execute unless data block -10 -60 0 Items.Items[{id:"voltaje_jurasico:adn_dino"}] run say FALLO la limpiadora saca ADN del ámbar
execute if data block -7 -60 0 Items.Items[{Slot:3,id:"voltaje_jurasico:huevo_dino",components:{"voltaje_jurasico:especie":"raptor"}}] run say OK el secuenciador monta un huevo de raptor
execute unless data block -7 -60 0 Items.Items[{Slot:3,id:"voltaje_jurasico:huevo_dino",components:{"voltaje_jurasico:especie":"raptor"}}] run say FALLO el secuenciador monta un huevo de raptor
execute if entity @e[type=voltaje_jurasico:estegosaurio,nbt={Tono:2}] run say OK del huevo nace un estegosaurio con su color
execute unless entity @e[type=voltaje_jurasico:estegosaurio,nbt={Tono:2}] run say FALLO del huevo nace un estegosaurio con su color
execute if data block -2 -60 0 Items.Items[{Slot:1,id:"voltaje_jurasico:huevo_dino"}] run say OK y el otro huevo sigue en su nido
execute unless data block -2 -60 0 Items.Items[{Slot:1,id:"voltaje_jurasico:huevo_dino"}] run say FALLO y el otro huevo sigue en su nido
execute if entity @e[tag=j1,x=9,y=-61,z=1,dx=6,dy=4,dz=6] run say OK el raptor no sale de una valla con corriente
execute unless entity @e[tag=j1,x=9,y=-61,z=1,dx=6,dy=4,dz=6] run say FALLO el raptor no sale de una valla con corriente
execute store result score cr prueba run data get entity @e[tag=j3,limit=1] Saciado
execute if score cr prueba matches 21.. run say OK el triceratops va a comer al comedero
execute unless score cr prueba matches 21.. run say FALLO el triceratops va a comer al comedero
execute unless entity @e[tag=vaca] run say OK el raptor caza la vaca
execute if entity @e[tag=vaca] run say FALLO el raptor caza la vaca
execute if block 3 -58 24 voltaje_jurasico:hoja_puerta[abierta=false] run say OK la puerta tiene sus hojas, cerradas
execute unless block 3 -58 24 voltaje_jurasico:hoja_puerta[abierta=false] run say FALLO la puerta tiene sus hojas, cerradas
setblock 0 -60 25 redstone_block
setblock 0 -60 23 redstone_block
