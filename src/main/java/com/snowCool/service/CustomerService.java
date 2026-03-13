package com.snowCool.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.snowCool.dto.CustomerDTO;

public interface CustomerService {
    CustomerDTO createCustomer(CustomerDTO customerDTO,String username);
    CustomerDTO getCustomerById(int id);
    List<CustomerDTO> getAllCustomers();
    CustomerDTO updateCustomer(int id, CustomerDTO customerDTO);
    void deleteCustomer(int id);
    Page<CustomerDTO> getCustomersPage(Pageable pageable);
    public Page<CustomerDTO> search(String name, String contactNumber, String email , int page , int size);
    public List<CustomerDTO> searchCustomers(String name, String contactNumber, String email);
    public double getCustomersDeposite(int customerId);
}
