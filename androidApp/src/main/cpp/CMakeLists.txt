cmake_minimum_required(VERSION 3.22.1)
project(bloodlist_core C)

set(BLOOD_CORE_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../build/blood_core")

add_library(blood_core_static STATIC IMPORTED)
set_target_properties(blood_core_static PROPERTIES
    IMPORTED_LOCATION "${BLOOD_CORE_DIR}/libblood_core.a"
)

add_library(bloodlist_core SHARED
    bloodlist_bridge.c
)

target_include_directories(bloodlist_core PRIVATE
    "${BLOOD_CORE_DIR}"
)

target_compile_options(bloodlist_core PRIVATE
    -O2
    -Wall
    -Wextra
)

target_link_options(bloodlist_core PRIVATE
    -Wl,-z,max-page-size=16384
)

target_link_libraries(bloodlist_core
    blood_core_static
    log
    m
    dl
)
