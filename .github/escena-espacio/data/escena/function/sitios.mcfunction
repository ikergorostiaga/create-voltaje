gamerule sendCommandFeedback false
summon marker -40 -60 41 {Tags:["sitio0"]}
data modify entity @e[tag=sitio0,limit=1] CustomName set from block -40 -60 40 LastOutput
execute as @e[tag=sitio0,limit=1] run say SITIO dunas_marcianas
summon marker -39 -60 41 {Tags:["sitio1"]}
data modify entity @e[tag=sitio1,limit=1] CustomName set from block -39 -60 40 LastOutput
execute as @e[tag=sitio1,limit=1] run say SITIO mesetas_marcianas
summon marker -38 -60 41 {Tags:["sitio2"]}
data modify entity @e[tag=sitio2,limit=1] CustomName set from block -38 -60 40 LastOutput
execute as @e[tag=sitio2,limit=1] run say SITIO canon_marciano
summon marker -37 -60 41 {Tags:["sitio3"]}
data modify entity @e[tag=sitio3,limit=1] CustomName set from block -37 -60 40 LastOutput
execute as @e[tag=sitio3,limit=1] run say SITIO volcan_marciano
summon marker -36 -60 41 {Tags:["sitio4"]}
data modify entity @e[tag=sitio4,limit=1] CustomName set from block -36 -60 40 LastOutput
execute as @e[tag=sitio4,limit=1] run say SITIO hielos_marcianos
