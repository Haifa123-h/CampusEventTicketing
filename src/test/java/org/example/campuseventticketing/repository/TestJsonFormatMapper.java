// Keeps the isolated H2 test unit independent of a JSON-B implementation.
package org.example.campuseventticketing.repository;

import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.type.descriptor.java.JavaType;
import org.hibernate.type.format.FormatMapper;

/** Rejects JSON mappings because the test persistence unit has no JSON attributes. */
public final class TestJsonFormatMapper implements FormatMapper {
    /** Creates the test-only mapper. */
    public TestJsonFormatMapper() {
        // Hibernate creates this mapper from the test persistence-unit property.
    }

    /** Rejects JSON reads because no test entity uses a JSON column.
     * @param charSequence the JSON source text
     * @param javaType the requested Java type
     * @param options the Hibernate wrapper options
     * @param <T> the requested Java type
     * @return never returns because this mapper is intentionally unsupported
     */
    @Override
    public <T> T fromString(
            CharSequence charSequence, JavaType<T> javaType, WrapperOptions options) {
        throw new UnsupportedOperationException("JSON mapping is not used by this test persistence unit");
    }

    /** Rejects JSON writes because no test entity uses a JSON column.
     * @param value the value to format
     * @param javaType the Java type descriptor
     * @param options the Hibernate wrapper options
     * @param <T> the value type
     * @return never returns because this mapper is intentionally unsupported
     */
    @Override
    public <T> String toString(T value, JavaType<T> javaType, WrapperOptions options) {
        throw new UnsupportedOperationException("JSON mapping is not used by this test persistence unit");
    }
}
