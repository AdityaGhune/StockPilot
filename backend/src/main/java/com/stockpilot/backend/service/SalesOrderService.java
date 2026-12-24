package com.stockpilot.backend.service;

import com.stockpilot.backend.dto.SalesOrder.SalesOrderRequest;
import com.stockpilot.backend.dto.SalesOrder.SalesOrderResponse;

import java.util.List;

public interface SalesOrderService {

    SalesOrderResponse createSalesOrder(  SalesOrderRequest request,
                                          String createdByEmail);

    List<SalesOrderResponse> getAllSalesOrders();

    SalesOrderResponse getSalesOrderById(Long id);

    SalesOrderResponse completeSalesOrder(Long id);

    SalesOrderResponse cancelSalesOrder(Long id);
}
