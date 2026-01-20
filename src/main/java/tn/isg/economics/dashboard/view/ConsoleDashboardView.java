package tn.isg.economics.dashboard.view;

import tn.isg.economics.dashboard.model.DashboardStatistics;
import tn.isg.economics.dashboard.util.AsciiChartUtils;

import java.util.Map;
import java.util.Scanner;

/** Console dashboard (Java Core). */
public class ConsoleDashboardView implements DashboardView {
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void showTitle(String title) {
        System.out.println();
        System.out.println("====================================================");
        System.out.println(title);
        System.out.println("====================================================");
    }

    @Override
    public void showMenu() {
        System.out.println();
        System.out.println("1) Charger données + prédire");
        System.out.println("2) Voir statistiques");
        System.out.println("3) Filtrer (produit / confiance)");
        System.out.println("4) Afficher graphique (bar/line/pie)");
        System.out.println("5) Générer rapport (LLM/fallback)");
        System.out.println("6) Exporter (CSV/JSON/Markdown)");
        System.out.println("7) Undo / Redo filtre");
        System.out.println("0) Quitter");
    }

    @Override
    public String ask(String question) {
        System.out.print(question + " ");
        return scanner.nextLine().trim();
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void showStatistics(DashboardStatistics s) {
        System.out.println();
        System.out.println("---- Statistiques ----");
        System.out.printf("Total prédictions: %d%n", s.totalPredictions());
        System.out.printf("Prix moyen: %.2f%n", s.averagePrice());
        System.out.printf("Min / Max: %.2f / %.2f%n", s.minPrice(), s.maxPrice());
        System.out.printf("Écart-type: %.2f%n", s.standardDeviation());
        System.out.printf("Confiance moyenne: %.0f%%%n", s.averageConfidence() * 100);

        if (!s.productRevenue().isEmpty()) {
            System.out.println("Distribution (somme prix) par produit:");
            s.productRevenue().forEach((k, v) -> System.out.printf("- %s: %.2f%n", k, v));
        }
    }

    @Override
    public void showChart(String title, Map<String, Double> series) {
        System.out.println();
        System.out.println("---- " + title + " ----");
        System.out.println(AsciiChartUtils.barChart(series, 40));
    }
}
