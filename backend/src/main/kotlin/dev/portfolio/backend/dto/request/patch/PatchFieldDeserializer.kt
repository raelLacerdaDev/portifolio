package dev.portfolio.backend.dto.request.patch

import dev.portfolio.backend.dto.request.PatchField
import tools.jackson.core.JsonParser
import tools.jackson.databind.BeanProperty
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.JavaType
import tools.jackson.databind.ValueDeserializer

class PatchFieldDeserializer(
    private val valueType: JavaType? = null,
) : ValueDeserializer<PatchField<Any>>() {
    override fun createContextual(
        context: DeserializationContext,
        property: BeanProperty?,
    ): ValueDeserializer<*> {
        val wrapperType = property?.type ?: context.contextualType
        return PatchFieldDeserializer(requireNotNull(wrapperType?.containedType(0)))
    }

    override fun deserialize(parser: JsonParser, context: DeserializationContext): PatchField<Any> =
        PatchField.Value(context.readValue<Any>(parser, requireNotNull(valueType)))

    override fun getNullValue(context: DeserializationContext): PatchField<Any> = PatchField.Clear

    override fun getAbsentValue(context: DeserializationContext): PatchField<Any> = PatchField.Omitted
}
