package dev.portfolio.backend.dto.request

import dev.portfolio.backend.dto.request.patch.PatchFieldDeserializer
import tools.jackson.databind.annotation.JsonDeserialize

@JsonDeserialize(using = PatchFieldDeserializer::class)
sealed interface PatchField<out T : Any> {
    data object Omitted : PatchField<Nothing>
    data object Clear : PatchField<Nothing>
    data class Value<T : Any>(val value: T) : PatchField<T>
}

internal fun <T : Any> PatchField<T>.suppliedValue(): T? = (this as? PatchField.Value)?.value
