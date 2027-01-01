package com.pocketstudio.app.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * S-82-6: « La première ouverture de la bibliothèque ne fige pas l'écran. » The lists of names are long to build the first
 * time: the home has them built aside, before the library asks for them on the screen's thread.
 */
class P58FirstOpeningTest {
    /** The app's classes as a phone just starting has them: nothing built yet, whatever ran before in this JVM. */
    private class Fresh(parent: ClassLoader) : ClassLoader(parent) {
        override fun loadClass(name: String, resolve: Boolean): Class<*> = synchronized(this) {
            if (!name.startsWith("com.pocketstudio.")) return super.loadClass(name, resolve)
            findLoadedClass(name) ?: run {
                val bytes = parent.getResourceAsStream(name.replace('.', '/') + ".class")?.use { it.readBytes() } ?: throw ClassNotFoundException(name)
                defineClass(name, bytes, 0, bytes.size)
            }
        }
    }

    private fun lazies(names: Class<*>) = names.declaredFields.filter { Lazy::class.java.isAssignableFrom(it.type) }.associate { f ->
        f.isAccessible = true
        f.name.removeSuffix("\$delegate") to (f.get(null) as Lazy<*>)
    }

    @Test
    fun theNamesAreBuiltBeforeTheLibraryOpens() {
        val app = Fresh(javaClass.classLoader!!)
        val names = app.loadClass("com.pocketstudio.model.DefaultNames")
        val all = lazies(names)
        assertEquals("they are built on demand", emptyList<String>(), all.filterValues { it.isInitialized() }.keys.toList())
        val gate = app.loadClass("com.pocketstudio.app.onboarding.LaunchGate")
        gate.getConstructor(Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType).newInstance(true, false)
        val end = System.nanoTime() + 20_000_000_000
        while (all.values.any { !it.isInitialized() } && System.nanoTime() < end) Thread.sleep(50)
        assertEquals("left for the screen's thread", emptyList<String>(), all.filterValues { !it.isInitialized() }.keys.toList())
    }
}
