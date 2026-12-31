execute store result score a prueba run voltaje_espacio venus calor @a[limit=1]
execute if score a prueba matches 12.. run say OK abajo el traje se calienta
execute unless score a prueba matches 12.. run say FALLO abajo el traje se calienta
tellraw @a {"score":{"name":"a","objective":"prueba"}}
execute if entity @a[advancements={voltaje_espacio:gondola=true,voltaje_espacio:suelo_venus=true}] run say OK y da los logros de la góndola y del suelo
execute unless entity @a[advancements={voltaje_espacio:gondola=true,voltaje_espacio:suelo_venus=true}] run say FALLO y da los logros de la góndola y del suelo
