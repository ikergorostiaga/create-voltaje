execute store result score a prueba run voltaje_cromo ciudad estado @a[limit=1]
execute if score a prueba matches 2 run say OK se lleva el coche marcado
execute unless score a prueba matches 2 run say FALLO se lleva el coche marcado
voltaje_cromo ciudad llevar @a[limit=1]
schedule function escena:e555c 6s
