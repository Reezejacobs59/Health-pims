package com.healthfirst.ui.panels;

import java.math.BigDecimal;

/** One line item in a Point-of-Sale cart / bill. */
public class CartLine {
    int medicineId;
    String name;
    BigDecimal price;
    int quantity;
    int availableStock;

    BigDecimal lineTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
