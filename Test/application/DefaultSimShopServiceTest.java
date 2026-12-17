package application;

import domain.SimSale;
import domain.SimSaleRepository;
import domain.Tariffs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefaultSimShopServiceTest {

    private FakeRepo repo;
    private DefaultSimShopService service;

    @BeforeEach
    void setUp() {
        repo = new FakeRepo();
        service = new DefaultSimShopService(repo, new SimShopFilter(), new StatisticsCalculator());
    }

    @Test
    @DisplayName("addSale: корректные данные -> null и запись добавлена")
    void addSale_valid() {
        String err = service.addSale("Анна Смирнова", "4512", "123456", "450-001",
                "+79121234567", "03.12.2026", "Безлим");
        assertNull(err);
        assertEquals(1, repo.size());
        SimSale s = repo.snapshot().get(0);
        assertEquals("Анна Смирнова", s.fullName());
        assertEquals("+79121234567", s.phone());
        assertEquals("Безлим", s.tariff());
        assertEquals(900, s.price());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Иван", "Иван 123"})
    @DisplayName("addSale: плохое ФИО -> ошибка, ничего не добавлено")
    void addSale_badName(String name) {
        String err = service.addSale(name, "4512", "123456", "450-001",
                "+79121234567", "03.12.2026", "Безлим");
        assertNotNull(err);
        assertEquals(0, repo.size());
    }

    @Test
    @DisplayName("addSale: дубликат телефона -> ошибка")
    void addSale_duplicatePhone() {
        assertNull(service.addSale("Анна Смирнова", "4512", "123456", "450-001",
                "+79121234567", "03.12.2026", "Безлим"));
        String err = service.addSale("Иван Петров", "4512", "234567", "450-002",
                "+79121234567", "03.12.2026", "Старт");
        assertEquals("Телефон: этот номер уже оформлен", err);
        assertEquals(1, repo.size());
    }

    @Test
    @DisplayName("addSale: дубликат находится при разных форматах телефона")
    void addSale_duplicatePhoneDifferentFormat() {
        assertNull(service.addSale("Анна Смирнова", "4512", "123456", "450-001",
                "+79121234567", "03.12.2026", "Безлим"));
        String err = service.addSale("Иван Петров", "4512", "234567", "450-002",
                "8 (912) 123-45-67", "03.12.2026", "Старт");
        assertEquals("Телефон: этот номер уже оформлен", err);
    }

    @Test
    @DisplayName("addSale: неизвестный тариф -> ошибка")
    void addSale_unknownTariff() {
        String err = service.addSale("Анна Смирнова", "4512", "123456", "450-001",
                "+79121234567", "03.12.2026", "Неизвестный");
        assertEquals("Тариф: выберите корректный тариф", err);
        assertEquals(0, repo.size());
    }

    @Test
    @DisplayName("addSale: невалидная дата -> ошибка")
    void addSale_badDate() {
        String err = service.addSale("Анна Смирнова", "4512", "123456", "450-001",
                "+79121234567", "32.12.2026", "Безлим");
        assertEquals("Дата: формат ДД.ММ.ГГГГ и существование даты", err);
    }

    @Test
    @DisplayName("getFilteredSales: делегирует в filter")
    void getFilteredSales_delegates() {
        repo.seed(sale("Анна Смирнова", "Безлим"));
        repo.seed(sale("Иван Петров", "Старт"));
        assertEquals(1, service.getFilteredSales("Безлим", null).size());
        assertEquals(1, service.getFilteredSales(null, "анна").size());
        assertEquals(0, service.getFilteredSales("Безлим", "иван").size());
    }

    @Test
    @DisplayName("getTotalCount: размер репозитория")
    void getTotalCount() {
        assertEquals(0, service.getTotalCount());
        repo.seed(sale("Анна Смирнова", "Безлим"));
        assertEquals(1, service.getTotalCount());
    }

    // --- фейк ---
    private static class FakeRepo implements SimSaleRepository {
        private final List<SimSale> list = new ArrayList<>();
        @Override public List<SimSale> findAll() { return new ArrayList<>(list); }
        @Override public void add(SimSale sale) { list.add(sale); }
        @Override public boolean existsByPhone(String phone) {
            return list.stream().anyMatch(s -> s.phone().equals(phone));
        }
        int size() { return list.size(); }
        List<SimSale> snapshot() { return new ArrayList<>(list); }
        void seed(SimSale s) { list.add(s); }
    }

    private static SimSale sale(String name, String tariff) {
        return new SimSale(java.time.LocalDate.of(2026, 12, 3), name,
                "4512", "123456", "450-001", "+79121234567", tariff,
                Tariffs.getPrice(tariff));
    }
}