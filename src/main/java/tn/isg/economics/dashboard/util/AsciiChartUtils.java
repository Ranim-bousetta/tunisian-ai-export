package tn.isg.economics.dashboard.util;

import java.util.*;
import java.util.stream.Collectors;

/** ASCII chart utilities (Java Core). */
public final class AsciiChartUtils {
    private AsciiChartUtils() {}

    public static String barChart(Map<String, Double> data, int width) {
        if (data == null || data.isEmpty()) return "(no data)";
        double max = data.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);

        StringBuilder sb = new StringBuilder();
        data.forEach((k, v) -> {
            int bars = (int) Math.round((v / max) * width);
            sb.append(String.format("%-15s | %s %.2f%n", trim(k, 15), "#".repeat(Math.max(0, bars)), v));
        });
        return sb.toString();
    }

    public static String pieChart(Map<String, Double> data) {
        if (data == null || data.isEmpty()) return "(no data)";
        double sum = data.values().stream().mapToDouble(Double::doubleValue).sum();
        if (sum <= 0) return "(no data)";

        return data.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .map(e -> String.format("%-20s : %6.2f%%", trim(e.getKey(), 20), (e.getValue() / sum) * 100))
                .collect(Collectors.joining("\n"));
    }

    public static String lineChart(Map<String, Double> data, int width, int height) {
        if (data == null || data.isEmpty()) return "(no data)";
        List<Map.Entry<String, Double>> points = new ArrayList<>(data.entrySet());
        double min = points.stream().mapToDouble(e -> e.getValue()).min().orElse(0);
        double max = points.stream().mapToDouble(e -> e.getValue()).max().orElse(1);
        if (Math.abs(max - min) < 1e-9) max = min + 1;

        char[][] canvas = new char[height][width];
        for (char[] row : canvas) Arrays.fill(row, ' ');

        int n = points.size();
        for (int i = 0; i < n; i++) {
            double v = points.get(i).getValue();
            int x = (int) Math.round((i / (double) Math.max(1, n - 1)) * (width - 1));
            int y = (int) Math.round((1 - (v - min) / (max - min)) * (height - 1));
            canvas[y][x] = '*';
        }

        StringBuilder sb = new StringBuilder();
        for (char[] row : canvas) sb.append(new String(row)).append('\n');
        sb.append(String.format("min=%.2f max=%.2f%n", min, max));
        sb.append("keys: ").append(points.stream().map(Map.Entry::getKey).collect(Collectors.joining(", ")));
        return sb.toString();
    }

    private static String trim(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, Math.max(0, max - 1)) + "…";
    }
}
