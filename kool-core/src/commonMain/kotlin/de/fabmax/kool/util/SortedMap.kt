package de.fabmax.kool.util

/**
 * Naive implementation of a sorted map. Look-up has log(n) complexity, insertion and removal have linear complexity.
 */
open class SortedMap<K: Any, V> : AbstractMutableMap<K, V>() {
    private val elements = mutableListOf<MutableMap.MutableEntry<K, V>>()

    override val entries: MutableSet<MutableMap.MutableEntry<K, V>> = EntriesView()

    override fun put(key: K, value: V): V? {
        val insertI = indexOfKeyGreaterEqual(key)
        if (insertI < size && cmp(elements[insertI].key, key) == 0) {
            val existingVal = elements[insertI].value
            elements[insertI] = KeyValue(key, value)
            return existingVal

        } else {
            val newEntry = KeyValue(key, value)
            elements.add(insertI, newEntry)
            return null
        }
    }

    override fun remove(key: K): V? {
        val existingI = indexOfKeyGreaterEqual(key)
        if (existingI < size && cmp(elements[existingI].key, key) == 0) {
            val existingVal = elements[existingI].value
            elements.removeAt(existingI)
            return existingVal
        } else {
            return null
        }
    }

    override fun putAll(from: Map<out K, V>) {
        from.forEach { (k, v) -> put(k, v) }
    }

    override fun clear() {
        elements.clear()
    }

    override val size: Int get() = elements.size

    override fun isEmpty(): Boolean = elements.isEmpty()

    override fun containsKey(key: K): Boolean {
        val i = indexOfKeyGreaterEqual(key)
        return i < size && cmp(elements[i].key, key) == 0
    }

    override fun containsValue(value: V): Boolean = elements.any { it.value == value }

    override fun get(key: K): V? {
        val i = indexOfKeyGreaterEqual(key)
        return if (i < size && cmp(elements[i].key, key) == 0) elements[i].value else null
    }

    fun firstEntry(): MutableMap.MutableEntry<K, V> = elements.first()

    fun lastEntry(): MutableMap.MutableEntry<K, V> = elements.last()

    fun lowerEntry(key: K): MutableMap.MutableEntry<K, V>? {
        return elements.getOrNull(indexOfKeyGreaterEqual(key) - 1)
    }

    fun higherEntry(key: K): MutableMap.MutableEntry<K, V>? {
        val i = indexOfKeyGreaterEqual(key)
        val elem = elements.getOrNull(i)
        return if (elem != null && cmp(elem.key, key) == 0) {
            elements.getOrNull(i + 1)
        } else {
            elem
        }
    }

    fun floorEntry(key: K): MutableMap.MutableEntry<K, V>? {
        val i = indexOfKeyGreaterEqual(key)
        val elem = elements.getOrNull(i)
        return if (elem != null && cmp(elem.key, key) == 0) {
            elem
        } else {
            elements.getOrNull(i - 1)
        }
    }

    fun ceilingEntry(key: K): MutableMap.MutableEntry<K, V>? {
        return elements.getOrNull(indexOfKeyGreaterEqual(key))
    }

    fun firstKey(): K = firstEntry().key
    fun firstValue(): V = firstEntry().value

    fun lastKey(): K = lastEntry().key
    fun lastValue(): V = lastEntry().value

    fun lowerKey(key: K): K? = lowerEntry(key)?.key
    fun lowerValue(key: K): V? = lowerEntry(key)?.value

    fun higherKey(key: K): K? = higherEntry(key)?.key
    fun higherValue(key: K): V? = higherEntry(key)?.value

    fun floorKey(key: K): K? = floorEntry(key)?.key
    fun floorValue(key: K): V? = floorEntry(key)?.value

    fun ceilingKey(key: K): K? = ceilingEntry(key)?.key
    fun ceilingValue(key: K): V? = ceilingEntry(key)?.value

    private fun indexOfKeyGreaterEqual(key: K): Int {
        var l = -1
        var r = elements.size
        while (l + 1 < r) {
            val m = (l + r) ushr 1
            if (cmp(elements[m].key, key) >= 0) {
                r = m
            } else {
                l = m
            }
        }
        return r
    }

    @Suppress("UNCHECKED_CAST")
    private fun cmp(a: K, b: K): Int = (a as Comparable<K>).compareTo(b)

    private data class KeyValue<K, V>(override val key: K, override var value: V) : MutableMap.MutableEntry<K, V> {
        override fun equals(other: Any?): Boolean =
            other is Map.Entry<*, *> && key == other.key && value == other.value

        override fun hashCode(): Int = key.hashCode() xor value.hashCode()

        override fun setValue(newValue: V): V {
            val prev = value
            value = newValue
            return prev
        }
    }

    private inner class EntriesView : AbstractMutableSet<MutableMap.MutableEntry<K, V>>() {
        override val size: Int get() = elements.size

        override fun iterator(): MutableIterator<MutableMap.MutableEntry<K, V>> = elements.iterator()

        override fun add(element: MutableMap.MutableEntry<K, V>): Boolean =
            throw UnsupportedOperationException("Adding elements to entry set is not allowed")

        override fun clear() = this@SortedMap.clear()
    }
}