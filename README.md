# Java Reinforcement Learning Project

Ce projet implémente plusieurs agents d’apprentissage par renforcement (Q-Learning, Value Iteration, Policy Iteration) appliqués à un environnement défini en Java, avec une interface JavaFX.

## Prérequis

### Maven

Assure-toi que [Maven](https://maven.apache.org/) est installé :

mvn -version

sudo apt install maven -y

# Lancement du projet

## Un script exec est fourni pour compiler et exécuter automatiquement le projet.

chmod +x exec       # (à faire une seule fois pour rendre le script exécutable)

./exec -t           # Lance en mode terminal 

./exec              # Lance avec l’interface graphique JavaFX (plus complete et interessante)

La version interactive inclue, simple, youtube et tiktaktoe, il est possible d'executer a l'infini des apprentissages avec simple et youtube pour bien voir les differentes strategies et comment elles peuvent varier ou non. Pour tiktaktoe, l'entrainement prend un certain temps a faire surtout pour policy iteration, mais lorsqu'il est entrainé on peut jouer et rejouer contre le model a l'infini.