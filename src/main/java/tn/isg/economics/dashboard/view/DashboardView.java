package tn.isg.economics.dashboard.view;

import tn.isg.economics.dashboard.model.DashboardStatistics;

import java.util.Map;

/** View contract (MVC). */
public interface DashboardView {
    void showTitle(String title);
    void showMenu();
    String ask(String question);
    void showMessage(String message);
    void showStatistics(DashboardStatistics stats);
    void showChart(String title, Map<String, Double> series);
}
