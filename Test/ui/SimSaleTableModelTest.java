package ui;

import domain.SimSale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimSaleTableModelTest {

    private SimSaleTableModel model;

    @BeforeEach
    void setUp() {
        model = new SimSaleTableModel();
    }

    @Test
    @DisplayName("Пустая модель: 0 строк, 7 колонок")
    void emptyModel() {
        assertEquals(0, model.getRowCount());
        assertEquals(7, model.getColumnCount());
        assertEquals("№", model.getColumnName(0));
        assertEquals("Паспорт", model.getColumnName(6));
    }

    @Test
    @DisplayName("setData: строки и значения колонок")
    void setData_fillsRows() {
        SimSale s = new SimSale(LocalDate.of(2026, 12, 3), "Анна Смирнова",
                "4512", "123456", "450-001", "+79121234567", "Безлим", 900);
        model.setData(List.of(s));

        assertEquals(1, model.getRowCount());
        assertEquals(1, model.getValueAt(0, 0));                  // №
        assertEquals("2026-12-03", model.getValueAt(0, 1));       // Дата
        assertEquals("Анна Смирнова", model.getValueAt(0, 2));    // ФИО
        assertEquals("+79121234567", model.getValueAt(0, 3));     // Телефон
        assertEquals("Безлим", model.getValueAt(0, 4));           // Тариф
        assertEquals(900, model.getValueAt(0, 5));                // Цена
        assertEquals("4512 123456", model.getValueAt(0, 6));      // Паспорт
    }

    @Test
    @DisplayName("setData(null): пустая модель, не падает")
    void setData_null() {
        model.setData(null);
        assertEquals(0, model.getRowCount());
    }

    @Test
    @DisplayName("Модель только для чтения: isCellEditable = false")
    void notEditable() {
        SimSale s = new SimSale(LocalDate.of(2026, 12, 3), "Анна Смирнова",
                "4512", "123456", "450-001", "+79121234567", "Безлим", 900);
        model.setData(List.of(s));
        assertFalse(model.isCellEditable(0, 0));
    }
}