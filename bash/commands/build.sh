#!/usr/bin/env bash

source commands/java.sh

# Module path directory, where every module jar goes
create_mods_dir() {
    mkdir -p src/mods
}

# # Composed commands

demo() {
   create_mods_dir
   build_demo 
}

engine() {
    create_mods_dir
    build_engine
}

# Build all in one shot
all() {
    create_mods_dir
    engine && demo
}

