#!/bin/bash

# Maven wrapper for Unix/Linux/macOS

WRAPPER_TIMEOUT=900

# Determinar JAVA_HOME
if [ -z "$JAVA_HOME" ]; then
    JAVA_EXE="java"
else
    JAVA_EXE="$JAVA_HOME/bin/java"
fi

# Verificar si java existe
if ! command -v $JAVA_EXE &> /dev/null; then
    echo "Error: JAVA_HOME is not set and no 'java' command could be found in your PATH."
    echo ""
    echo "Please set the JAVA_HOME variable in your environment to match the"
    echo "location of your Java installation."
    exit 1
fi

# Verificar si Maven está descargado
MAVEN_HOME="$HOME/.m2/wrapper/dists/apache-maven-3.9.6"
if [ ! -d "$MAVEN_HOME" ]; then
    echo "Descargando Maven..."
    mkdir -p "$HOME/.m2/wrapper"
    curl -L -o "$HOME/.m2/wrapper/apache-maven-3.9.6-bin.zip" https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.6/apache-maven-3.9.6-bin.zip
    unzip -q "$HOME/.m2/wrapper/apache-maven-3.9.6-bin.zip" -d "$HOME/.m2/wrapper/dists"
fi

export PATH="$MAVEN_HOME/bin:$PATH"
mvn "$@"
