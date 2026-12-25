package com.pocketstudio.app

/**
 * The label of an app-wide (« transverse ») test: `scripts/bench/garde-transverse.sh` plays every class that carries it,
 * and nothing else has to change. One line, at the start of the line, just above the class:
 *
 *     @com.pocketstudio.app.GardeTransverse
 *
 * The script reads it in the sources; the full name needs no import. A class that goes red at a package's CI without it
 * gets it in the same go (its line in `scripts/bench/garde-classes.txt`, if it has one, leaves in the same commit).
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
annotation class GardeTransverse
