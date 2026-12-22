package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.supplier.SupplierRequest;
import com.stockpilot.backend.dto.supplier.SupplierResponse;
import com.stockpilot.backend.dto.supplier.SupplierUpdateRequest;
import com.stockpilot.backend.entity.Supplier;
import com.stockpilot.backend.exception.SupplierNotFoundException;
import com.stockpilot.backend.repository.SupplierRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;


    public SupplierServiceImpl(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    private SupplierResponse mapToResponse(Supplier supplier) {

        return new SupplierResponse(
                supplier.getId(),
                supplier.getName(),
                supplier.getContactPerson(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.getAddress(),
                supplier.isActive()
        );
    }

    @Override
    public SupplierResponse createSupplier(SupplierRequest request){
        Supplier supplier = new Supplier(
                request.name().trim(),
                request.contactPerson(),
                request.email(),
                request.phone(),
                request.address()

        );

        Supplier savedSupplier = supplierRepository.save(supplier);

        return mapToResponse(savedSupplier);
    }

    @Override
    public List<SupplierResponse> getAllSuppliers() {

        return supplierRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public SupplierResponse getSupplierById(Long id) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(()->new SupplierNotFoundException(
                        "No supplier with id: "+id
                ));

        return mapToResponse(supplier);
    }

    @Override
    public SupplierResponse updateSupplier(Long id, SupplierUpdateRequest request) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(()->new SupplierNotFoundException(
                        "No supplier found with id: "+id
                ));


        supplier.setName(request.name().trim());
        supplier.setContactPerson(request.contactPerson());
        supplier.setEmail(request.email());
        supplier.setPhone(request.phone());
        supplier.setAddress(request.address());

        Supplier updatedSupplier = supplierRepository.save(supplier);

        return mapToResponse(updatedSupplier);
    }

    @Override
    public void deactivateSupplier(Long id) {

        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(()->new SupplierNotFoundException(
                        "No supplier found with id: "+id
                ));

        supplier.setActive(false);

        supplierRepository.save(supplier);

    }


}
