execute if entity @a[nbt={Dimension:"voltaje_espacio:marte"}] run say OK el jugador llega a Marte
execute unless entity @a[nbt={Dimension:"voltaje_espacio:marte"}] run say FALLO el jugador llega a Marte
execute if entity @a[advancements={voltaje_espacio:marte=true}] run say OK el logro de Marte
execute unless entity @a[advancements={voltaje_espacio:marte=true}] run say FALLO el logro de Marte
say ESCENA 223
schedule function escena:e224 22s
