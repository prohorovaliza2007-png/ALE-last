package domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PhoneNormalizerTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "+79121234567", "89121234567", "79121234567",
            "+7 912 123-45-67", "8 (912) 123-45-67",
            "9121234567", "912-123-45-67", "  +79121234567  "
    })
    @DisplayName("isValid: корректные форматы")
    void isValid_validFormats(String phone) {
        assertTrue(PhoneNormalizer.isValid(phone));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "123", "123456789012", "abcdefghij",
            "+7abc1234567", "912123456", "91212345678"})
    @DisplayName("isValid: некорректные форматы")
    void isValid_invalidFormats(String phone) {
        assertFalse(PhoneNormalizer.isValid(phone));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "+79121234567", "89121234567", "79121234567",
            "+7 912 123-45-67", "8 (912) 123-45-67", "9121234567"
    })
    @DisplayName("normalize: все форматы дают +7XXXXXXXXXX")
    void normalize_allFormats(String phone) {
        assertEquals("+79121234567", PhoneNormalizer.normalize(phone));
    }

    @Test
    @DisplayName("normalize: некорректный номер -> null")
    void normalize_invalid_returnsNull() {
        assertNull(PhoneNormalizer.normalize("123"));
        assertNull(PhoneNormalizer.normalize(null));
        assertNull(PhoneNormalizer.normalize(""));
    }
}