package infrastructure;

import domain.SimSale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemorySimSaleRepositoryTest {

    private InMemorySimSaleRepository repo;

    @BeforeEach
    void setUp() {
        repo = new InMemorySimSaleRepository();
    }

    @Test
    @DisplayName("Стартовые данные: 12 записей")
    void startData_size() {
        assertEquals(12, repo.findAll().size());
    }

    @Test
    @DisplayName("findAll возвращает копию — изменения не влияют на репозиторий")
    void findAll_returnsCopy() {
        repo.findAll().clear();
        assertEquals(12, repo.findAll().size());
    }

    @Test
    @DisplayName("add добавляет запись")
    void add_increasesSize() {
        SimSale s = new SimSale(java.time.LocalDate.of(2026, 12, 3),
                "Тест Тестов", "4512", "123456", "450-001",
                "+79990000000", "Безлим", 900);
        repo.add(s);
        assertEquals(13, repo.findAll().size());
    }

    @Test
    @DisplayName("existsByPhone: находит существующий телефон")
    void existsByPhone_true() {
        assertTrue(repo.existsByPhone("+79121234567"));
    }

    @Test
    @DisplayName("existsByPhone: не находит несуществующий")
    void existsByPhone_false() {
        assertFalse(repo.existsByPhone("+79990000000"));
    }
}