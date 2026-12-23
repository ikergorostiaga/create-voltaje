tag @a remove sentado
execute as @a on vehicle on passengers run tag @s add sentado
execute if entity @a[tag=sentado] run say OK sentado en la tripulada
execute unless entity @a[tag=sentado] run say FALLO sentado en la tripulada
execute unless data block 9 -60 60 {Items:{Items:[{Slot:0,count:64}]}} run say OK la tripulada dispara
execute if data block 9 -60 60 {Items:{Items:[{Slot:0,count:64}]}} run say FALLO la tripulada dispara
say ESCENA 32
schedule function escena:e33 9s
