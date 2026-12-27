package dev.meloda.shelt.web.admin.panel.common

sealed class Field<out T> {
    data class Value<T>(val value: T) : Field<T>()
    data object Null : Field<Nothing>()
    data object Missing : Field<Nothing>()

    fun exists(): Boolean = this != Missing
    fun value(): T? = if (this is Value) this.value else null

    inline fun <reified T> value(default: T?): T? = when (this) {
        is Value -> this.value
        is Null -> null
        is Missing -> default
    } as T?

    fun valueNotNull(): T = (this as? Value)?.value!!

    fun <N> mapTo(mapper: (T) -> N): Field<N> {
        return when (this) {
            is Value<T> -> Value(mapper(this.value))
            Null -> Null
            Missing -> Missing
        }
    }

    fun <T> T?.asField(): Field<T> {
        return if (this == null) Null else Value(this)
    }

    fun <T> T?.asField(current: T?): Field<T> {
        return when {
            this == current -> Missing
            this == null -> Null
            else -> Value(this)
        }
    }

    fun <K, V> MutableMap<K, V?>.setIfExists(key: K, field: Field<V>) {
        if (field.exists()) {
            this[key] = field.value()
        }
    }
}
