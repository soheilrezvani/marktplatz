package io.github.soheilrezvani.core.data.time

fun interface TimeProvider {
    fun nowMillis(): Long
}
