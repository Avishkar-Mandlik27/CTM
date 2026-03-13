package com.snowCool.service;

import java.time.LocalDateTime;
import java.util.List;

import com.snowCool.dto.CylinderTransactionDTO;
import com.snowCool.model.ChallanType;

public interface CylinderTransactionService {
    CylinderTransactionDTO recordDelivery(int customerId, int challanId, String itemName, int quantity, String remarks);
    CylinderTransactionDTO recordReceipt(int customerId, int challanId, String itemName, int quantity, String remarks);
    CylinderTransactionDTO recordReturn(int customerId, int challanId, String itemName, int quantity, String remarks);

    List<CylinderTransactionDTO> listByCustomer(int customerId, LocalDateTime from, LocalDateTime to, ChallanType type, String itemName);
    List<CylinderTransactionDTO> listByChallan(int challanId);
}
