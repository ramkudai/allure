package com.example.qashop;

import java.util.List;

public record OrderRequest(String customerName, List<Long> productIds) {
}
