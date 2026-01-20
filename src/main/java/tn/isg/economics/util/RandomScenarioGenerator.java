package tn.isg.economics.util;

import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.MarketIndicator;
import tn.isg.economics.model.ProductType;

import java.time.LocalDate;
import java.util.Random;

/** Generates synthetic "what-if" scenarios. */
public final class RandomScenarioGenerator {
    private static final Random R = new Random();

    private RandomScenarioGenerator() {}

    public static ExportData randomScenario() {
        ProductType pt = ProductType.values()[R.nextInt(ProductType.values().length)];
        MarketIndicator ind = MarketIndicator.values()[R.nextInt(MarketIndicator.values().length)];

        double basePrice = switch (pt) {
            case OLIVE_OIL -> 3500;
            case DATES -> 2400;
            case CITRUS_FRUITS -> 950;
            case WHEAT -> 600;
            case TOMATOES -> 500;
            case PEPPERS -> 700;
        };

        double price = basePrice * (0.85 + R.nextDouble() * 0.4);
        double volume = 50 + R.nextDouble() * 200;
        String country = switch (R.nextInt(5)) {
            case 0 -> "France";
            case 1 -> "Italy";
            case 2 -> "Germany";
            case 3 -> "Spain";
            default -> "Netherlands";
        };

        return new ExportData(LocalDate.now(), pt, price, volume, country, ind);
    }
}
