package `in`.crossberry.andev

import java.util.concurrent.CopyOnWriteArrayList

/**
 * Small in-process console buffer used by the initial DevTools shell.
 * This is not a Chrome DevTools Protocol (CDP) implementation.
 */
object DevToolsLogStore {
    private val entries = CopyOnWriteArrayList<String>()

    fun add(message: String) {
        entries.add(message)
        while (entries.size > 300) entries.removeAt(0)
    }

    fun snapshot(): List<String> = entries.toList()
    fun clear() = entries.clear()
}
