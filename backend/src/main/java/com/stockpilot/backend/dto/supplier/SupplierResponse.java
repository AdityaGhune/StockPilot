
package com.stockpilot.backend.dto.supplier;

public record SupplierResponse(

        Long id,
        String name,
        String contactPerson,
        String email,
        String phone,
        String address,
        boolean active

) {
}