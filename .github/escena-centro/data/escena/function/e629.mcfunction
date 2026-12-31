ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode spectator @a
execute as @a run voltaje_planeta centro ver campamento_explorador 0
schedule function escena:e629a 16s
