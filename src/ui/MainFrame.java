package ui;

import application.SimShopListener;
import application.SimShopView;
import domain.SimSale;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame implements SimShopView {
    private final FormPanel formPanel = new FormPanel();
    private final FilterPanel filterPanel = new FilterPanel();
    private final TablePanel tablePanel = new TablePanel();
    private final StatsPanel statsPanel = new StatsPanel();
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel uniqueLabel = new JLabel("Уникальных клиентов: 0");

    public MainFrame() {
        setTitle("Салон связи — оформление SIM-карт");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.add(formPanel, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout(0, 8));
        tableContainer.add(filterPanel, BorderLayout.NORTH);
        tableContainer.add(tablePanel, BorderLayout.CENTER);
        centerPanel.add(tableContainer, BorderLayout.CENTER);

        centerPanel.add(statsPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(uniqueLabel, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
    }

    public void setListener(SimShopListener listener) {
        formPanel.getAddButton().addActionListener(e -> listener.onAdd());
        filterPanel.getTariffCombo().addActionListener(e -> listener.onFilterChanged());

        filterPanel.getNameField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { listener.onFilterChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { listener.onFilterChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { listener.onFilterChanged(); }
        });

        statsPanel.getPeriodCombo().addActionListener(e -> listener.onPeriodChanged());
        statsPanel.getStatTariffCombo().addActionListener(e -> listener.onStatTariffChanged());
    }

    @Override public String[] formValues() { return formPanel.formValues(); }
    @Override public String filterTariff() { return filterPanel.filterTariff(); }
    @Override public String filterName() { return filterPanel.filterName(); }
    @Override public String statPeriod() { return statsPanel.statPeriod(); }
    @Override public String statTariff() { return statsPanel.statTariff(); }

    @Override public void showTable(List<SimSale> list) { tablePanel.setData(list); }

    @Override public void showStatus(int shown, int total, int revenue, String average) {
        statusLabel.setText("Записей: " + shown + "  Выручка: " + revenue + " ₽  Средний чек: " + average);
        filterPanel.setInfo(shown, total);
    }

    @Override public void showPeriodCount(int n) { statsPanel.showPeriodCount(n); }
    @Override public void showTariffRevenue(int sum) { statsPanel.showTariffRevenue(sum); }
    @Override public void showTop3(List<String> lines) { statsPanel.showTop3(lines); }
    @Override public void showUnique(int n) { uniqueLabel.setText("Уникальных клиентов: " + n); }

    @Override public void showError(String message) { formPanel.setError(message); }
    @Override public void clearError() { formPanel.clearError(); }
}

