ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
say ESCENA 554
voltaje_cromo ciudad ir @a[limit=1] PARADA 0 0 0 0 0
voltaje_cromo ciudad encargo @a[limit=1] ajuste 0
schedule function escena:e554a 1s
