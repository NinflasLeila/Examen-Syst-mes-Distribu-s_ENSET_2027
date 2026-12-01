package com.tp.order;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLine {
    private String lineId;
    private String productId;
    private int quantity;
    private double unitPrice;
    private double discount; // en %
}
