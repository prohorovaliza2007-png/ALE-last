package application;

import domain.SimSale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimShopFilterTest {

    private SimShopFilter filter;
    private List<SimSale> all;

    @BeforeEach
    void setUp() {
        filter = new SimShopFilter();
        all = List.of(
                sale("Анна Смирнова", "Безлим"),
                sale("Иван Петров", "Старт"),
                sale("Ольга Иванова", "Оптимум"),
                sale("Мария Лебедева", "Безлим")
        );
    }

    @Test
    @DisplayName("Нет фильтров -> все записи")
    void noFilters_returnsAll() {
        assertEquals(4, filter.filter(all, null, null).size());
    }

    @Test
    @DisplayName("Тариф «Все» -> все записи")
    void tariffAll_returnsAll() {
        assertEquals(4, filter.filter(all, "Все", null).size());
    }

    @Test
    @DisplayName("Фильтр по тарифу")
    void byTariff() {
        List<SimSale> r = filter.filter(all, "Безлим", null);
        assertEquals(2, r.size());
        r.forEach(s -> assertEquals("Безлим", s.tariff()));
    }

    @Test
    @DisplayName("Поиск по имени без учёта регистра")
    void byName_caseInsensitive() {
        assertEquals(2, filter.filter(all, null, "анна").size());
        assertEquals(2, filter.filter(all, null, "АННА").size());
        assertEquals(2, filter.filter(all, null, "Анна").size());
    }

    @Test
    @DisplayName("Пустая строка как имя -> все записи")
    void emptyName_returnsAll() {
        assertEquals(4, filter.filter(all, null, "").size());
    }

    @Test
    @DisplayName("Несуществующее имя -> пусто")
    void unknownName_returnsEmpty() {
        assertTrue(filter.filter(all, null, "яяяя").isEmpty());
    }

    @Test
    @DisplayName("Комбинация: тариф + имя")
    void combined() {
        List<SimSale> r = filter.filter(all, "Безлим", "анна");
        assertEquals(1, r.size());
        assertEquals("Анна Смирнова", r.get(0).fullName());
    }

    private static SimSale sale(String name, String tariff) {
        return new SimSale(LocalDate.of(2026, 12, 3), name,
                "4512", "123456", "450-001", "+79121234567", tariff, 500);
    }
}