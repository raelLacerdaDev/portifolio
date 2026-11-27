package dev.portfolio.backend.dto.request.patch;

import dev.portfolio.backend.dto.request.PatchField;
import jakarta.validation.valueextraction.ExtractedValue;
import jakarta.validation.valueextraction.UnwrapByDefault;
import jakarta.validation.valueextraction.ValueExtractor;

@UnwrapByDefault
public final class PatchFieldValueExtractor implements ValueExtractor<PatchField<@ExtractedValue ?>> {
    @Override
    public void extractValues(PatchField<?> field, ValueReceiver receiver) {
        switch (field) {
            case PatchField.Omitted omitted -> { }
            case PatchField.Clear clear -> receiver.value(null, null);
            case PatchField.Value<?> value -> receiver.value(null, value.getValue());
        }
    }
}
