package infrastructure;

import domain.SimSale;
import domain.Tariffs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SimSaleParserTest {

    private SimSaleParser parser;

    @BeforeEach
    void setUp() {
        parser = new SimSaleParser(Tariffs.PRICES);
    }

    @Test
    @DisplayName("parse: корректная строка -> SimSale с нормализованным телефоном и ценой")
    void parse_valid() {
        String line = "03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим";
        SimSale s = parser.parse(line);

        assertNotNull(s);
        assertEquals(LocalDate.of(2026, 12, 3), s.date());
        assertEquals("Анна Смирнова", s.fullName());
        assertEquals("4512", s.passportSeries());
        assertEquals("123456", s.passportNumber());
        assertEquals("450-001", s.departmentCode());
        assertEquals("+79121234567", s.phone());
        assertEquals("Безлим", s.tariff());
        assertEquals(900, s.price());
    }

    @Test
    @DisplayName("parse: телефон без +7 нормализуется")
    void parse_normalizesPhone() {
        SimSale s = parser.parse(
                "03.12.2026; Анна Смирнова; 4512; 123456; 450-001; 89121234567; Безлим");
        assertNotNull(s);
        assertEquals("+79121234567", s.phone());
    }

    @Test
    @DisplayName("parse: null/пустая строка -> null")
    void parse_nullOrBlank() {
        assertNull(parser.parse(null));
        assertNull(parser.parse(""));
        assertNull(parser.parse("   "));
    }

    @Test
    @DisplayName("parse: не 7 полей -> null")
    void parse_wrongFieldCount() {
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567"));
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим; лишнее"));
    }

    @Test
    @DisplayName("parse: невалидные поля -> null")
    void parse_invalidFields() {
        assertNull(parser.parse("03.12.2026; Иван; 4512; 123456; 450-001; +79121234567; Безлим"));   // ФИО
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 451; 123456; 450-001; +79121234567; Безлим")); // серия
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 4512; 12345; 450-001; +79121234567; Безлим")); // номер
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 4512; 123456; 450001; +79121234567; Безлим")); // код
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 4512; 123456; 450-001; 123; Безлим"));    // телефон
        assertNull(parser.parse("32.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Безлим")); // дата
        assertNull(parser.parse("03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Неизвестный")); // тариф
    }

    @Test
    @DisplayName("parse: цена берётся из переданной карты")
    void parse_usesProvidedPrices() {
        SimSaleParser custom = new SimSaleParser(java.util.Map.of("Тест", 100));
        SimSale s = custom.parse("03.12.2026; Анна Смирнова; 4512; 123456; 450-001; +79121234567; Тест");
        assertNotNull(s);
        assertEquals(100, s.price());
    }
}