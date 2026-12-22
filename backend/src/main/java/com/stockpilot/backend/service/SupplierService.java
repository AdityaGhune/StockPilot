package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.supplier.SupplierRequest;
import com.stockpilot.backend.dto.supplier.SupplierResponse;
import com.stockpilot.backend.dto.supplier.SupplierUpdateRequest;

import java.util.List;

public interface SupplierService {

    SupplierResponse createSupplier(SupplierRequest request);

    List<SupplierResponse> getAllSuppliers();

    SupplierResponse getSupplierById(Long id);

    SupplierResponse updateSupplier(Long id, SupplierUpdateRequest request);

    void deactivateSupplier(Long id);
}
