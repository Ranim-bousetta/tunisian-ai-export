package tn.isg.economics.model;

import java.time.LocalDate;
import java.util.Set;

/** Dashboard filter preset. */
public record FilterPreset(
        Set<ProductType> productTypes,
        LocalDate fromDate,
        LocalDate toDate,
        Set<String> destinationCountries,
        double minConfidence
) { }
