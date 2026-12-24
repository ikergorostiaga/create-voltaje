execute if entity @a[advancements={voltaje_espacio:esclusa=true}] run say OK el logro de la esclusa
execute unless entity @a[advancements={voltaje_espacio:esclusa=true}] run say FALLO el logro de la esclusa
execute at @e[tag=b,limit=1] run tp @a ~-5 ~ ~3 118 8
say ESCENA 182
schedule function escena:e183 8s
