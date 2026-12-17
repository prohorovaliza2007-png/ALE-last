package domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    // --- ФИО ---
    @ParameterizedTest
    @ValueSource(strings = {"Иванов Иван", "Иванов-Петров Иван", "Анна Смирнова",
            "Иван Петров Сидоров", "  Иванов Иван  ", "Ёлкин Ёж"})
    @DisplayName("isValidFullName: корректные")
    void fullName_valid(String s) { assertTrue(Validators.isValidFullName(s)); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Иван", "Иван 123", "Иван@Петров", "Иван  Петров 2", " "})
    @DisplayName("isValidFullName: некорректные")
    void fullName_invalid(String s) { assertFalse(Validators.isValidFullName(s)); }

    // --- Серия ---
    @ParameterizedTest
    @ValueSource(strings = {"1234", "0000", "9999"})
    void series_valid(String s) { assertTrue(Validators.isValidPassportSeries(s)); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "12345", "abcd", "12 4"})
    void series_invalid(String s) { assertFalse(Validators.isValidPassportSeries(s)); }

    // --- Номер ---
    @ParameterizedTest
    @ValueSource(strings = {"123456", "000000"})
    void number_valid(String s) { assertTrue(Validators.isValidPassportNumber(s)); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12345", "1234567", "abcdef"})
    void number_invalid(String s) { assertFalse(Validators.isValidPassportNumber(s)); }

    // --- Код подразделения ---
    @ParameterizedTest
    @ValueSource(strings = {"123-456", "000-000"})
    void code_valid(String s) { assertTrue(Validators.isValidDepartmentCode(s)); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"12345", "12-3456", "123-45", "abc-def"})
    void code_invalid(String s) { assertFalse(Validators.isValidDepartmentCode(s)); }

    // --- Дата ---
    @ParameterizedTest
    @ValueSource(strings = {"03.12.2026", "01.01.2026", "29.02.2024", "31.12.2026"})
    void date_valid(String s) { assertTrue(Validators.isValidDate(s)); }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2026-12-03", "3.12.2026", "32.12.2026",
            "29.02.2023", "00.01.2026", "01.13.2026"})
    void date_invalid(String s) { assertFalse(Validators.isValidDate(s)); }

    // --- Телефон делегируется в PhoneNormalizer ---
    @Test
    void phone_delegatesToPhoneNormalizer() {
        assertTrue(Validators.isValidPhone("+79121234567"));
        assertFalse(Validators.isValidPhone("123"));
    }
}