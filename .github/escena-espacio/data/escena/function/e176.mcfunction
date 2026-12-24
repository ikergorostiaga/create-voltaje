execute if entity @a[advancements={voltaje_espacio:propulsores=true}] run say OK el logro de los propulsores
execute unless entity @a[advancements={voltaje_espacio:propulsores=true}] run say FALLO el logro de los propulsores
gamemode spectator @a
execute at @e[tag=r,limit=1] run tp @a ~8 ~0.3 ~3 180 8
say ESCENA 176
schedule function escena:fin 6s
