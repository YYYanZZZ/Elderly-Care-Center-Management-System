package com.neuedu.customerservice.controller;

import com.neuedu.customerservice.service.CustomerService;
import com.neuedu.po.Dto.AssignBedDto;
import com.neuedu.po.Dto.CustomerQueryDto;
import com.neuedu.po.Dto.MangerCustomerQueryDto;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping
public class CustomerController {
    @Autowired
    private CustomerService customerService;
    //    @Autowired
//    private GoOutApplyServie goOutApplyServie;
    //查询所有客户
    @RequestMapping("/customers")
    public CommonResult listCustomers(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                      @RequestParam(value = "size", defaultValue = "10") Integer size,
                                      @RequestParam(value = "name",required = false) String name,
                                      @RequestParam(value = "gender", required = false) String gender,
                                      @RequestParam(value = "phone", required = false) String phone,
                                      @RequestParam(value = "isCare", required = false) String isCare,
                                      @RequestParam(value = "blood_type",required = false) String bloodType,
                                      @RequestParam(value = "signal",defaultValue = "0") Integer signal)
    {
        return customerService.getUsers(page,size,name,gender,phone,isCare,bloodType,signal);
    }
    //给客户安排床位
    @RequestMapping("/assign")
    public CommonResult AssignCustomers(@RequestBody AssignBedDto assignBedDto){
        return customerService.AssignCustomers(assignBedDto);

    }
    @RequestMapping("/changecustomerbed")
    CommonResult changeCustomerBed(@RequestParam("customerId") Integer customerId,
                                   @RequestParam("newBedId") Integer newBedId){
        return  customerService.changeCustomerBed(customerId,newBedId);
    }
    @RequestMapping("/query-by-name")
    public CommonResult<List<CustomerQueryDto>> queryCustomersByName(@RequestParam("name") String name,
                                                                     @RequestParam(value = "signal",defaultValue = "0")Integer signal)
    {
        return  customerService.queryCustomersByName(name,signal);
    }
    @RequestMapping ("/get-name")
    public CommonResult<String> getCustomerName(@RequestParam("id") Integer id){
        return  customerService.getCustomerName(id);
    }
    @RequestMapping("/query-All")
    CommonResult<List<CustomerQueryDto>> queryAllCustomers(@RequestParam(value = "signal",defaultValue = "0")Integer signal){
        return customerService.queryAllCustomers(signal);
    }
    @RequestMapping("/manager-query-customers")
    CommonResult queryCustomers(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                @RequestParam(value = "size", defaultValue = "10") Integer size,
                                @RequestParam(value = "isCare",required = false) String isCare,
                                @RequestParam(value = "bedNumber", required = false) String bedNumber,
                                @RequestParam(value = "customerName", required = false) String customerName,
                                @RequestParam(value = "signal", defaultValue = "0") Integer signal)
    {
        return  customerService.ManagerQueryCustomer(page,size,isCare,bedNumber,customerName,signal);
    }
    @RequestMapping("/by-caregiver")
    public List<Customer> getCustomersByCaregiverId(@RequestParam("caregiverId") Integer caregiverId) {
        return customerService.getCustomersByCaregiverId(caregiverId);
    }
    @RequestMapping("/update-caregiver")
    public CommonResult updateCustomerCaregiver(@RequestParam("customerId")Integer customerId,@RequestParam("caregiverId") Integer caregiverId){
        return customerService.updateCustomerCaregiver(customerId,caregiverId);
    }
    @RequestMapping("/delete-caregiver")
    public CommonResult deleteCustomerCaregiver(@RequestParam("customerId")Integer customerId,@RequestParam("caregiverId") Integer caregiverId){
        return customerService.deleteCustomerCaregiver(customerId,caregiverId);
    }
    @RequestMapping("/customers-by-caregiverId")
    public CommonResult listCareGiverCustomers(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                      @RequestParam(value = "size", defaultValue = "10") Integer size,
                                      @RequestParam(value = "name",required = false) String name,
                                               @RequestParam(value = "signal" ,defaultValue = "0") Integer signal
                                      )
    {
        return customerService.listCareGiverCustomers(page,size,name,signal);
    }
    @RequestMapping("/query-by-caregiver")
    public CommonResult getCustomersByCaregiver(@RequestParam("caregiverId") Integer caregiverId) {
        return customerService.getCustomersByCaregiver(caregiverId);
    }
    @RequestMapping("/stats/gender-age")
    public CommonResult getCustomerGenderAgeStats() {
        return customerService.getCustomerGenderAgeStats();
    }

    @RequestMapping("/stats/age-groups")
    public CommonResult getCustomerAgeGroupStats() {
        return customerService.getCustomerAgeGroupStats();
    }
}
