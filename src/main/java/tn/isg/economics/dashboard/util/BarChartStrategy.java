package tn.isg.economics.dashboard.util;

import java.util.Map;

/** Bar chart strategy. */
public class BarChartStrategy implements ChartStrategy {
    @Override
    public String render(Map<String, Double> data, int width) {
        return AsciiChartUtils.barChart(data, width);
    }
}
