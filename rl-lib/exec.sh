#!/bin/bash

# Vérifie si le premier argument est "-t"
if [ "$1" == "-t" ]; then
    echo "Mode terminal (exec:java)"
    mvn clean
    mvn compile
    mvn exec:java
else
    echo "Mode graphique (javafx:run)"
    mvn clean
    mvn compile
    mvn javafx:run
fi
