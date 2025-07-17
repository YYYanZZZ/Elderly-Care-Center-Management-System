package com.neuedu.customerservice.service;

import com.neuedu.po.Dto.AssignBedDto;
import com.neuedu.po.Dto.CustomerQueryDto;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;

import java.util.List;

public interface CustomerService {
    CommonResult getUsers(Integer page, Integer size, String name, String gender, String phone, String isCare, String bloodType,Integer signal);

    CommonResult AssignCustomers(AssignBedDto assignBedDto);

    CommonResult addCustomer(Customer customer);

    CommonResult changeCustomerBed(Integer customerId, Integer newBedId);

    CommonResult<List<CustomerQueryDto>> queryCustomersByName(String name,Integer signal);

    CommonResult<String> getCustomerName(Integer id);

    CommonResult<List<CustomerQueryDto>> queryAllCustomers(Integer signal);

    CommonResult ManagerQueryCustomer(Integer page, Integer size, String isCare, String bedNumber, String customerName,Integer signal);

    List<Customer> getCustomersByCaregiverId(Integer caregiverId);

    CommonResult updateCustomerCaregiver(Integer customerId, Integer caregiverId);

    CommonResult deleteCustomerCaregiver(Integer customerId, Integer caregiverId);

    CommonResult listCareGiverCustomers(Integer page, Integer size,String name,Integer signal);

    CommonResult getCustomersByCaregiver(Integer caregiverId);

    CommonResult getCustomerGenderAgeStats();

    CommonResult getCustomerAgeGroupStats();
}
