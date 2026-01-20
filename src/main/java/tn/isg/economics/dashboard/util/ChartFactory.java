package tn.isg.economics.dashboard.util;

/** Factory: create chart strategies. */
public final class ChartFactory {
    private ChartFactory() {}
    public static ChartStrategy create(String type) {
        return switch (type.toLowerCase()) {
            case "line" -> new LineChartStrategy();
            case "pie" -> new PieChartStrategy();
            case "bar" -> new BarChartStrategy();
            default -> new BarChartStrategy();
        };
    }
}
