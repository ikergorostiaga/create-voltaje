execute if entity @a[advancements={voltaje_planeta:volar=true}] run say OK el tornado se lleva volando a un jugador
execute unless entity @a[advancements={voltaje_planeta:volar=true}] run say FALLO el tornado se lleva volando a un jugador
execute if entity @a[advancements={voltaje_planeta:aviso=true}] run say OK la estación avisa al jugador
execute unless entity @a[advancements={voltaje_planeta:aviso=true}] run say FALLO la estación avisa al jugador
