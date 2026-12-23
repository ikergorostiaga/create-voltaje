# se ha bajado agachándose
tag @a remove sentado
execute as @a on vehicle on passengers run tag @s add sentado
execute unless entity @a[tag=sentado] unless entity @e[type=voltaje_defensa:asiento_torreta] run say OK se baja de la tripulada
execute if entity @a[tag=sentado] run say FALLO se baja de la tripulada
execute as @a run ride @s dismount
kill @e[tag=orb]
function escena:e10
