package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.SupplierRequest;
import com.stockpilot.backend.dto.SupplierResponse;
import com.stockpilot.backend.dto.SupplierUpdateRequest;
import org.springframework.stereotype.Service;

import java.util.List;

public interface SupplierService {

    SupplierResponse createSupplier(SupplierRequest request);

    List<SupplierResponse> getAllSuppliers();

    SupplierResponse getSupplierById(Long id);

    SupplierResponse updateSupplier(Long id, SupplierUpdateRequest request);

    void deactivateSupplier(Long id);
}
