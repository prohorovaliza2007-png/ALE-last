package application;
import domain.SimSale;

import java.util.List;

public class SimShopPresenter implements SimShopListener {
    private final SimShopService service;
    private final SimShopView view;

    public SimShopPresenter(SimShopService service, SimShopView view) {
        this.service = service;
        this.view = view;
        refreshAll();
    }

    @Override
    public void onAdd() {
        String[] v = view.formValues();
        String error = service.addSale(v[0], v[1], v[2], v[3], v[4], v[5], v[6]);
        if (error == null) {
            view.clearError();
            refreshAll();
        } else {
            view.showError(error);
        }
    }

    @Override
    public void onFilterChanged() {
        refreshAll();
    }

    @Override
    public void onPeriodChanged() {
        refreshPeriodCount();
    }

    @Override
    public void onStatTariffChanged() {
        refreshTariffRevenue();
    }

    private void refreshAll() {
        // 1 раз получаем список и передаем везде
        List<SimSale> list = service.getFilteredSales(view.filterTariff(), view.filterName());

        view.showTable(list);
        view.showStatus(list.size(), service.getTotalCount(), service.revenue(list), service.average(list));
        view.showPeriodCount(service.countPeriod(list, view.statPeriod()));
        view.showTariffRevenue(service.revenueByTariff(list, view.statTariff()));
        view.showTop3(service.top3(list));
        view.showUnique(service.uniqueClients(list));
    }

    private void refreshPeriodCount() {
        List<SimSale> list = service.getFilteredSales(view.filterTariff(), view.filterName());
        view.showPeriodCount(service.countPeriod(list, view.statPeriod()));
    }

    private void refreshTariffRevenue() {
        List<SimSale> list = service.getFilteredSales(view.filterTariff(), view.filterName());
        view.showTariffRevenue(service.revenueByTariff(list, view.statTariff()));
    }
}
