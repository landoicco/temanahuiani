#!/usr/bin/env bash

# # For design compliance, the full name of the module to be build
# # needs to be defined on a variable

DEMO_PATH=src/demo/dev/licaza/ageofaliens
ENGINE_PATH=src/engine/dev/licaza/temanahuiani/engine
# Old module folders, emptied package by package into src/engine (ADR 0011)
COMMONS_PATH=src/commons/dev/licaza/temanahuiani/engine/commons
TOOLS_PATH=src/tools/dev/licaza/temanahuiani/engine/tools
CORE_PATH=src/core/dev/licaza/temanahuiani/engine/core

DEMO_MODULE=dev.licaza.ageofaliens
ENGINE_MODULE=dev.licaza.temanahuiani.engine


######################################################
# All Java-related commands (Compiling and packaging)
######################################################

# # For design compliance, we define a method for each module

# dev.licaza.ageofaliens
build_demo() {

    # Safety clean...
    rm -rf src/demo/target
    rm -f src/mods/${DEMO_MODULE}.jar

    javac \
        --module-path src/mods \
        -d src/demo/target \
        ${DEMO_PATH}/configs/**.java \
        ${DEMO_PATH}/main/**.java \
        ${DEMO_PATH}/scenes/**.java \
        ${DEMO_PATH}/ui/**.java \
        ${DEMO_PATH}/inputs/**.java \
        src/demo/module-info.java \
        || return 1

    cp -r src/res/** src/demo/target/

    jar \
        -cvfe src/mods/${DEMO_MODULE}.jar \
        ${DEMO_MODULE}.main.Game \
        -C src/demo/target .
}

# dev.licaza.temanahuiani.engine
build_engine() {

    # Safety clean...
    rm -rf src/engine/target
    rm -f src/mods/${ENGINE_MODULE}.jar

    javac \
        -d src/engine/target \
        ${ENGINE_PATH}/commons/misc/**.java \
        ${ENGINE_PATH}/commons/events/**.java \
        ${ENGINE_PATH}/commons/actors/**.java \
        ${ENGINE_PATH}/commons/api/**.java \
        ${ENGINE_PATH}/commons/objects/**.java \
        ${ENGINE_PATH}/tools/math/**.java \
        ${ENGINE_PATH}/tools/helpers/**.java \
        ${ENGINE_PATH}/tools/gui/**.java \
        ${CORE_PATH}/managers/**.java \
        ${CORE_PATH}/main/**.java \
        src/engine/module-info.java \
        || return 1

    jar -cvf src/mods/${ENGINE_MODULE}.jar -C src/engine/target .
}

# # Method for properly list the involved java modules to be build

build_all_java_modules() {
    # # Engine module...
    build_engine &&
        # # Demo game module...
        build_demo
}
