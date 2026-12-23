execute if entity @e[tag=heli,y=-57,dy=60,x=-60,dx=200,z=-250,dz=200] run say OK el helicóptero vuela
execute unless entity @e[tag=heli,y=-57,dy=60,x=-60,dx=200,z=-250,dz=200] run say FALLO el helicóptero vuela
data get entity @e[tag=heli,limit=1] Pos
execute if entity @e[tag=heli,nbt={Balas:200}] run say FALLO el helicóptero dispara
execute unless entity @e[tag=heli,nbt={Balas:200}] run say OK el helicóptero dispara
execute as @a run ride @s dismount
kill @e[tag=heli]
gamemode spectator @a
tp @a 28 -56 -149 150 8
say ESCENA 82
schedule function escena:e83 9s
