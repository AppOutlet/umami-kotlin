package dev.appoutlet.kombu.core.umami

import dev.appoutlet.kombu.core.allopen.Open
import dev.appoutlet.umami.util.headers.SuspendMutableMap
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.core.annotation.Single

@Suppress("TooManyFunctions")
@Open
@Single
class KSafeHeaders(private val kSafe: KSafe) : SuspendMutableMap<String, String> {
    override suspend fun put(key: String, value: String): String {
        kSafe.put(key, value)
        kSafe.put(INDEX_KEY, keys() + key)
        return value
    }

    override suspend fun remove(key: String): String? {
        val currentValue = kSafe.get<String?>(key = key, defaultValue = null)
        kSafe.delete(key)
        kSafe.put(INDEX_KEY, keys() - key)
        return currentValue
    }

    override suspend fun putAll(from: Map<out String, String>) {
        from.forEach { (key, value) -> put(key, value) }
    }

    override suspend fun clear() {
        keys().forEach { kSafe.delete(it) }
        kSafe.delete(INDEX_KEY)
    }

    override suspend fun keys(): Set<String> = kSafe.get(INDEX_KEY, emptySet<String>())

    override suspend fun values(): Collection<String> =
        keys().mapNotNull { kSafe.get<String?>(key = it, defaultValue = null) }

    override suspend fun entries(): Set<Map.Entry<String, String>> = keys()
        .mapNotNull { key -> kSafe.get<String?>(key = key, defaultValue = null)?.let { key to it } }
        .toMap()
        .entries

    override suspend fun containsKey(key: String): Boolean = kSafe.get<String?>(key = key, defaultValue = null) != null

    override suspend fun get(key: String): String? = kSafe.get<String?>(key = key, defaultValue = null)

    override suspend fun isEmpty(): Boolean = keys().isEmpty()

    override suspend fun size(): Int = keys().size

    private companion object {
        const val INDEX_KEY = "headers-keys"
    }
}
