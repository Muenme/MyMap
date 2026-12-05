package com.example.data.mapper

/** Enum по имени или null, если такого имени нет. */
inline fun <reified E : Enum<E>> enumValueOrNull(name: String?): E? =
    enumValues<E>().firstOrNull { it.name == name }