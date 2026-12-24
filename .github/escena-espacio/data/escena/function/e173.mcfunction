execute if entity @a[advancements={voltaje_espacio:rover=true}] run say OK el logro del rover
execute unless entity @a[advancements={voltaje_espacio:rover=true}] run say FALLO el logro del rover
time set 18000
say ESCENA 173
schedule function escena:e174 12s
