# Voltaje: Cromo 0.5: el Ciberespacio
forceload add 2000 2000
execute store result score cr prueba run voltaje_cromo ciber plano
execute if score cr prueba matches 0 run say OK los servidores de la red no se pisan y sus códigos tienen solución
execute unless score cr prueba matches 0 run say FALLO los servidores de la red no se pisan y sus códigos tienen solución
execute store result score cr prueba run voltaje_cromo ciber premios
execute if score cr prueba matches 0 run say OK los servidores y los discos dan premio
execute unless score cr prueba matches 0 run say FALLO los servidores y los discos dan premio
execute store result score cr prueba run voltaje_cromo ciber mundo 0
execute if score cr prueba matches 0 run say OK se puede recorrer el servidor 1 de punta a punta
execute unless score cr prueba matches 0 run say FALLO se puede recorrer el servidor 1 de punta a punta
execute store result score cr prueba run voltaje_cromo ciber mundo 1
execute if score cr prueba matches 0 run say OK se puede recorrer el servidor 2 de punta a punta
execute unless score cr prueba matches 0 run say FALLO se puede recorrer el servidor 2 de punta a punta
execute store result score cr prueba run voltaje_cromo ciber mundo 2
execute if score cr prueba matches 0 run say OK se puede recorrer el servidor 3 de punta a punta
execute unless score cr prueba matches 0 run say FALLO se puede recorrer el servidor 3 de punta a punta
execute store result score cr prueba run voltaje_cromo ciber mundo 3
execute if score cr prueba matches 0 run say OK se puede recorrer el servidor 4 de punta a punta
execute unless score cr prueba matches 0 run say FALLO se puede recorrer el servidor 4 de punta a punta
schedule function prueba:ciber_mirar 3s
