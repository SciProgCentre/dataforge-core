@file:Suppress("UNUSED_PARAMETER")

package space.kscience.dataforge.meta

import kotlinx.serialization.json.*
import space.kscience.dataforge.meta.descriptors.MetaDescriptor
import space.kscience.dataforge.meta.descriptors.get
import space.kscience.dataforge.names.NameIndexComparator
import space.kscience.dataforge.names.NameToken

private const val jsonArrayKey: String = "@jsonArray"

public val Meta.Companion.JSON_ARRAY_KEY: String get() = jsonArrayKey

/**
 * @param descriptor reserved for custom serialization in future
 */
public fun Value.toJson(descriptor: MetaDescriptor? = null): JsonElement = when (type) {
    ValueType.NUMBER -> JsonPrimitive(numberOrNull)
    ValueType.STRING -> JsonPrimitive(string)
    ValueType.BOOLEAN -> JsonPrimitive(boolean)
    ValueType.LIST -> JsonArray(list.map { it.toJson(descriptor) })
    ValueType.NULL -> JsonNull
}

//Use these methods to customize JSON key mapping
private fun String.toJsonKey(descriptor: MetaDescriptor?) = descriptor?.attributes?.get("jsonName").string ?: this

/**
 * Converts this meta node to a JSON representation, preserving indexed same-name child nodes.
 *
 * Child nodes with the same body name are serialized as JSON arrays ordered by their name indices.
 * A child index is included in the serialized object only when it is needed to preserve the original
 * index value. If this node has no child items, its value is serialized directly, or an empty JSON
 * object is returned when the value is absent.
 *
 * @param descriptor optional descriptor used to resolve child descriptors, index key names, and value serialization.
 * @param index optional index of this node among same-name siblings to include in the resulting JSON object.
 * @return the JSON element representing this meta node.
 */
private fun Meta.toJsonWithIndex(descriptor: MetaDescriptor?, index: String?): JsonElement = if (items.isEmpty()) {
    value?.toJson(descriptor) ?: JsonObject(emptyMap())
} else {
    val pairs: MutableList<Pair<String, JsonElement>> = items.entries.groupBy {
        it.key.body
    }.mapTo(ArrayList()) { (body, list) ->
        val childDescriptor = descriptor?.nodes?.get(body)
        if (list.size == 1) {
            val (token, element) = list.first()
            //do not add an empty element
            val child: JsonElement = element.toJsonWithIndex(childDescriptor, token.index)
            if (token.index == null) {
                body to child
            } else {
                body to JsonArray(listOf(child))
            }
        } else {
            val elements: List<JsonElement> = list
                .sortedWith(compareBy(NameIndexComparator) { it.key.index })
                .mapIndexed { index, entry ->
                    //Use index if it is not equal to the item order
                    val actualIndex = if (index.toString() != entry.key.index) entry.key.index else null
                    entry.value.toJsonWithIndex(childDescriptor, actualIndex)
                }
            body to JsonArray(elements)
        }
    }

    //Add index if needed
    if (index != null) {
        pairs += (descriptor?.indexKey ?: Meta.INDEX_KEY) to JsonPrimitive(index)
    }

    //Add value if needed
    if (value != null) {
        pairs += Meta.VALUE_KEY to value!!.toJson(descriptor)
    }

    JsonObject(pairs.toMap())
}

/**
 * Convert Meta to [JsonElement]. Meta with children is converted to [JsonObject].
 * Meta without children is converted to either [JsonPrimitive] or [JsonArray] depending on the value type.
 * An empty Meta is converted to an empty JsonObject.
 */
public fun Meta.toJson(descriptor: MetaDescriptor? = null): JsonElement {

    // evaluate json array case. No other items but json array elements should be present
    getIndexedList(Meta.JSON_ARRAY_KEY).takeIf { it.isNotEmpty() }?.let { arrayMeta ->
        check(items.none { it.key.body != Meta.JSON_ARRAY_KEY }) { "Only json array elements are allowed in array element" }
        return JsonArray(arrayMeta.map { it.toJson() })
    }

    return toJsonWithIndex(descriptor, null)
}

/**
 * Convert a Json primitive to a [Value]
 */
public fun JsonPrimitive.toValue(descriptor: MetaDescriptor?): Value = when (this) {
    JsonNull -> Null
    else -> {
        if (isString) {
            content.asValue()
        } else {
            //consider using LazyParse
            Value.parse(content)
        }
    }
}

/**
 * Turn this [JsonElement] into a [ListValue] with recursion or return null if it contains objects
 */
private fun JsonElement.toValueOrNull(descriptor: MetaDescriptor?): Value? = when (this) {
    is JsonPrimitive -> toValue(descriptor)
    is JsonObject -> get(Meta.VALUE_KEY)?.toValueOrNull(descriptor)

    is JsonArray -> if (isEmpty()) {
        ListValue.EMPTY
    } else if (all { it is JsonPrimitive }) {
        val values = map { it.toValueOrNull(descriptor) }
        values.map { it ?: return null }.asValue()
    } else {
        null
    }
}

/**
 * Fill a mutable map with children produced from [element] with given top level [key]
 */
private fun MutableMap<NameToken, SealedMeta>.addJsonElement(
    key: String,
    element: JsonElement,
    descriptor: MetaDescriptor?,
) {
    when (element) {
        is JsonPrimitive -> put(NameToken(key), Meta(element.toValue(descriptor)))
        is JsonArray -> {
            val value = element.toValueOrNull(descriptor)
            if (value != null) {
                put(NameToken(key), Meta(value))
            } else {
                val indexKey = descriptor?.indexKey ?: Meta.INDEX_KEY
                element.forEachIndexed { serial, childElement ->

                    val index = if (element.size == 1) {
                        null
                    } else {
                        (childElement as? JsonObject)
                            ?.get(indexKey)?.jsonPrimitive?.content
                            ?: serial.toString()
                    }

                    val child: SealedMeta = when (childElement) {
                        is JsonObject -> childElement.toMeta(descriptor)
                        is JsonArray -> {
                            val childValue = childElement.toValueOrNull(null)
                            if (childValue == null) {
                                childElement.toMeta(descriptor)
                            } else {
                                Meta(childValue)
                            }
                        }

                        is JsonPrimitive -> Meta(childElement.toValue(null))
                    }
                    put(NameToken(key, index), child)
                }
            }
        }

        is JsonObject -> {
            val indexKey = descriptor?.indexKey ?: Meta.INDEX_KEY
            val index = element[indexKey]?.jsonPrimitive?.content
            put(NameToken(key, index), element.toMeta(descriptor))
        }
    }
}

public fun JsonObject.toMeta(descriptor: MetaDescriptor? = null): SealedMeta {
    val map = LinkedHashMap<NameToken, SealedMeta>()
    forEach { (key, element) ->
        if (key != Meta.VALUE_KEY) {
            map.addJsonElement(key, element, descriptor?.get(key))
        }
    }
    return SealedMeta(get(Meta.VALUE_KEY)?.toValueOrNull(descriptor), map)
}

public fun JsonArray.toMeta(descriptor: MetaDescriptor? = null): SealedMeta = if (all { it is JsonPrimitive }) {
    Meta(map { it.toValueOrNull(descriptor) ?: error("Unreachable: should not contain objects") }.asValue())
} else {
    val elements = linkedMapOf<NameToken, SealedMeta>().apply {
        this@toMeta.forEachIndexed { index, element ->
            put(
                NameToken(Meta.JSON_ARRAY_KEY, if (this@toMeta.size == 1) null else index.toString()),
                element.toMeta(descriptor)
            )
        }
    }
    SealedMeta(null, elements)
}

public fun JsonElement.toMeta(descriptor: MetaDescriptor? = null): SealedMeta = when (this) {
    is JsonPrimitive -> Meta(toValue(descriptor))
    is JsonObject -> toMeta(descriptor)
    is JsonArray -> toMeta(descriptor)
}