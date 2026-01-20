package tn.isg.economics.model;

import java.time.LocalDate;

/** Immutable export record (record). */
public record ExportData(
        LocalDate date,
        ProductType productType,
        double pricePerTon,
        double volume,
        String destinationCountry,
        MarketIndicator indicator
) {
    public ExportData {
        if (date == null) throw new IllegalArgumentException("date is required");
        if (productType == null) throw new IllegalArgumentException("productType is required");
        if (destinationCountry == null || destinationCountry.isBlank()) {
            throw new IllegalArgumentException("destinationCountry is required");
        }
        if (pricePerTon < 0) throw new IllegalArgumentException("Price cannot be negative");
        if (volume < 0) throw new IllegalArgumentException("Volume cannot be negative");
    }
}
