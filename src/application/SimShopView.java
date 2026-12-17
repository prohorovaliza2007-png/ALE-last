package application;
import java.util.List;
import domain.SimSale;

public interface SimShopView {
    String[] formValues(); // [ФИО, Серия, Номер, Код, Телефон, Дата, Тариф]
    String filterTariff();
    String filterName();
    String statPeriod();
    String statTariff();

    void showTable(List<SimSale> list);
    void showStatus(int shown, int total, int revenue, String average);
    void showPeriodCount(int n);
    void showTariffRevenue(int sum);
    void showTop3(List<String> lines);
    void showUnique(int n);

    void showError(String message);
    void clearError();
}

