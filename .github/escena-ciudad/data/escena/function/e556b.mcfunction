execute store result score a prueba run voltaje_cromo ciudad estado @a[limit=1]
execute if score a prueba matches 2 run say OK el cliente lo acompaña
execute unless score a prueba matches 2 run say FALLO el cliente lo acompaña
voltaje_cromo ciudad llevar @a[limit=1]
schedule function escena:e556c 9s
