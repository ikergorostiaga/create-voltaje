tag @a remove sentado
execute as @a on vehicle if entity @s[type=voltaje:patinete] run data merge entity @s {Energia:20000}
execute as @a on vehicle on passengers run tag @s add sentado
execute if entity @a[tag=sentado] run say OK montado en el patinete
execute unless entity @a[tag=sentado] run say FALLO montado en el patinete
say ESCENA 10
schedule function escena:e11 25s
