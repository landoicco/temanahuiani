#!/usr/bin/env bash

# # For design compliance, the full name of the module to be build
# # needs to be defined on a variable

DEMO_PATH=src/demo/dev/licaza/ageofaliens
ENGINE_PATH=src/engine/dev/licaza/temanahuiani/engine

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

    # Under a package path, so only the game module can read them (ADR 0012).
    # TODO(ADR 0012): drop src/res once every asset is in src/demo/res
    local res=src/demo/target/${DEMO_MODULE//.//}/res
    mkdir -p "$res"
    cp -r src/res/. src/demo/res/. "$res"/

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
        ${ENGINE_PATH}/core/managers/**.java \
        ${ENGINE_PATH}/core/main/**.java \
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
