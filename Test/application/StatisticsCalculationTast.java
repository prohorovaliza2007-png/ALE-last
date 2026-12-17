package application;

import domain.SimSale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsCalculatorTest {

    private final StatisticsCalculator calc = new StatisticsCalculator();

    // --- countPeriod ---
    @Test
    @DisplayName("countPeriod: День = 03.12.2026")
    void countPeriod_day() {
        List<SimSale> list = List.of(
                sale("03.12.2026", "Безлим"),
                sale("03.12.2026", "Старт"),
                sale("02.12.2026", "Безлим"));
        assertEquals(2, calc.countPeriod(list, "День"));
    }

    @Test
    @DisplayName("countPeriod: Неделя = 27.11–03.12 включительно")
    void countPeriod_week() {
        List<SimSale> list = List.of(
                sale("27.11.2026", "Безлим"), // граница — входит
                sale("26.11.2026", "Старт"),   // до недели — не входит
                sale("03.12.2026", "Старт"),   // граница — входит
                sale("04.12.2026", "Старт"));  // после — не входит
        assertEquals(2, calc.countPeriod(list, "Неделя"));
    }

    @Test
    @DisplayName("countPeriod: Месяц = декабрь 2026")
    void countPeriod_month() {
        List<SimSale> list = List.of(
                sale("01.12.2026", "Безлим"),
                sale("31.12.2026", "Старт"),
                sale("30.11.2026", "Старт"),  // ноябрь — не входит
                sale("01.01.2027", "Старт")); // другой год — не входит
        assertEquals(2, calc.countPeriod(list, "Месяц"));
    }

    @Test
    @DisplayName("countPeriod: Год = 2026")
    void countPeriod_year() {
        List<SimSale> list = List.of(
                sale("01.01.2026", "Безлим"),
                sale("31.12.2026", "Старт"),
                sale("31.12.2025", "Старт"),  // 2025 — не входит
                sale("01.01.2027", "Старт")); // 2027 — не входит
        assertEquals(2, calc.countPeriod(list, "Год"));
    }

    @Test
    @DisplayName("countPeriod: неизвестный период -> 0")
    void countPeriod_unknown() {
        assertEquals(0, calc.countPeriod(List.of(sale("03.12.2026", "Безлим")), "Квартал"));
    }

    @Test
    @DisplayName("countPeriod: null/пустой список -> 0")
    void countPeriod_nullOrEmpty() {
        assertEquals(0, calc.countPeriod(null, "День"));
        assertEquals(0, calc.countPeriod(List.of(), "День"));
        assertEquals(0, calc.countPeriod(List.of(sale("03.12.2026", "Безлим")), null));
    }

    // --- revenue ---
    @Test
    @DisplayName("revenue: сумма цен")
    void revenue_sums() {
        List<SimSale> list = List.of(
                sale("03.12.2026", "Безлим", 900),
                sale("03.12.2026", "Старт", 300));
        assertEquals(1200, calc.revenue(list));
    }

    @Test
    @DisplayName("revenue: null -> 0")
    void revenue_null() {
        assertEquals(0, calc.revenue(null));
    }

    // --- average ---
    @Test
    @DisplayName("average: пустой список -> «—»")
    void average_empty() {
        assertEquals("—", calc.average(List.of()));
        assertEquals("—", calc.average(null));
    }

    @Test
    @DisplayName("average: формат с двумя знаками")
    void average_format() {
        List<SimSale> list = List.of(
                sale("03.12.2026", "Безлим", 900),
                sale("03.12.2026", "Старт", 300));
        assertEquals("600.00", calc.average(list));
    }

    // --- revenueByTariff ---
    @Test
    @DisplayName("revenueByTariff: только указанный тариф")
    void revenueByTariff_filters() {
        List<SimSale> list = List.of(
                sale("03.12.2026", "Безлим", 900),
                sale("03.12.2026", "Старт", 300),
                sale("03.12.2026", "Безлим", 900));
        assertEquals(1800, calc.revenueByTariff(list, "Безлим"));
        assertEquals(300, calc.revenueByTariff(list, "Старт"));
        assertEquals(0, calc.revenueByTariff(list, "Премиум"));
        assertEquals(0, calc.revenueByTariff(null, "Безлим"));
    }

    // --- top3 ---
    @Test
    @DisplayName("top3: считает по тарифам, сортирует по убыванию, при равенстве — по алфавиту")
    void top3_countsAndSorts() {
        List<SimSale> list = List.of(
                sale("03.12.2026", "Безлим"),
                sale("03.12.2026", "Безлим"),
                sale("03.12.2026", "Старт"),
                sale("03.12.2026", "Старт"),
                sale("03.12.2026", "Оптимум"));
        List<String> top = calc.top3(list);
        assertEquals(3, top.size());
        assertEquals("Безлим — 2", top.get(0));
        assertEquals("Старт — 2", top.get(1));
        assertEquals("Оптимум — 1", top.get(2));
    }

    @Test
    @DisplayName("top3: меньше 3 тарифов -> возвращает сколько есть")
    void top3_fewerThan3() {
        List<SimSale> list = List.of(sale("03.12.2026", "Безлим"));
        assertEquals(List.of("Безлим — 1"), calc.top3(list));
    }

    @Test
    @DisplayName("top3: пустой/null -> пустой список")
    void top3_empty() {
        assertEquals(List.of(), calc.top3(List.of()));
        assertEquals(List.of(), calc.top3(null));
    }

    // --- uniqueClients ---
    @Test
    @DisplayName("uniqueClients: уникальность по серии+номеру паспорта")
    void uniqueClients_byPassport() {
        List<SimSale> list = List.of(
                new SimSale(LocalDate.of(2026, 12, 3), "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", "Безлим", 900),
                new SimSale(LocalDate.of(2026, 12, 3), "Анна Смирнова", "4512", "123456", "450-001", "+79121234569", "Премиум", 1500), // тот же паспорт
                new SimSale(LocalDate.of(2026, 12, 3), "Иван Петров", "4512", "234567", "450-002", "+79121234568", "Старт", 300));
        assertEquals(2, calc.uniqueClients(list));
    }

    @Test
    @DisplayName("uniqueClients: null -> 0")
    void uniqueClients_null() {
        assertEquals(0, calc.uniqueClients(null));
    }

    // --- фабрика ---
    private static SimSale sale(String date, String tariff) {
        return sale(date, tariff, 500);
    }

    private static SimSale sale(String date, String tariff, int price) {
        return new SimSale(
                LocalDate.parse(date, java.time.format.DateTimeFormatter.ofPattern("dd.MM.uuuu")),
                "Анна Смирнова", "4512", "123456", "450-001", "+79121234567", tariff, price);
    }
}