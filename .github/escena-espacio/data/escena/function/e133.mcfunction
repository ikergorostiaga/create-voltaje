execute if entity @a[nbt={Dimension:"voltaje_espacio:luna"}] run say OK el jugador llega a la Luna
execute unless entity @a[nbt={Dimension:"voltaje_espacio:luna"}] run say FALLO el jugador llega a la Luna
execute if entity @a[nbt={OnGround:1b}] run data get entity @a[limit=1] Pos
schedule function escena:e133b 24s
say ESCENA 133
schedule function escena:e134 40s
