package tn.isg.economics.dashboard.util;

import java.util.Map;

/** Pie chart strategy. */
public class PieChartStrategy implements ChartStrategy {
    @Override
    public String render(Map<String, Double> data, int width) {
        return AsciiChartUtils.pieChart(data);
    }
}
