package com.neuedu.customerservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neuedu.customerservice.Feign.BedFeignClient;
import com.neuedu.customerservice.Feign.UserFeign;
import com.neuedu.customerservice.dto.CustomerDto;
import com.neuedu.customerservice.interceptor.JWTInterceptor;
import com.neuedu.customerservice.interceptor.JWTUtil;
import com.neuedu.customerservice.mapper.CheckInRecordMapper;
import com.neuedu.customerservice.mapper.CustomerMapper;
import com.neuedu.customerservice.service.CustomerService;
import com.neuedu.po.Dto.AssignBedDto;
import com.neuedu.po.Dto.BedDto;
import com.neuedu.po.Dto.CustomerQueryDto;
import com.neuedu.po.Dto.MangerCustomerQueryDto;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.customer.CheckInRecord;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    CheckInRecordMapper checkInRecordMapper;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private BedFeignClient bedFeignClient;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserFeign userFeign;

    @Override
    public CommonResult getUsers(Integer page, Integer size, String name,
                                 String gender, String phone, String isCare, String bloodType,Integer signal) {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        //查询条件
        if(StringUtils.hasText(name)){
            wrapper.like("name",name);
        }
        if(StringUtils.hasText(phone)){
            wrapper.like("phone",phone);
        }
        if(StringUtils.hasText(gender)){
            wrapper.like("gender",gender);
        }
        if(StringUtils.hasText(isCare)){
            wrapper.like("is_care",isCare);
        }
        if(StringUtils.hasText(bloodType)){
            wrapper.like("blood_type",bloodType);
        }
        if(signal==1) {
            wrapper.ne("status", "正常退住");
            wrapper.ne("status", "死亡退住");
        }
        // 3. 分页查询
        Page<Customer> pageParam = new Page<>(page, size);
        Page<Customer> resultPage = customerMapper.selectPage(pageParam,wrapper);

        // 4. 获取每个客户的入住信息和床位信息
        List<CustomerDto> customerDtoList = new ArrayList<>();
        for (Customer customer : resultPage.getRecords()) {
            CustomerDto customerDto = new CustomerDto();
            customerDto.setCustomer(customer);

            // 获取入住记录
            QueryWrapper<CheckInRecord> checkInWrapper = new QueryWrapper<>();
            checkInWrapper.eq("customer_id", customer.getId());
            CheckInRecord checkInRecord = checkInRecordMapper.selectOne(checkInWrapper);

            if (checkInRecord != null) {
                customerDto.setCheckInTime(checkInRecord.getCheckInTime());
                customerDto.setContractEndTime(checkInRecord.getContractEndTime());
            }
            String rawToken = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("token");
            // TODO: 调用床位服务获取床位信息
            // 如果客户有床位ID，则调用床位服务获取详细信息
            if (customer.getBedId() != null) {
                // TODO: 实现床位服务调用
                CommonResult result =bedFeignClient.getBedById(customer.getBedId(),rawToken);
                if (result.getCode() == 200) {
                    BedDto bedDto = objectMapper.convertValue(result.getResult(), BedDto.class);
                    customerDto.setBedNumber(bedDto.getBedNumber());
                    customerDto.setRoomName(bedDto.getRoomName());
                    customerDto.setBuildingName(bedDto.getBuildingName());
                    customerDto.setFloorName(bedDto.getFloor());
                }
            }
            customerDtoList.add(customerDto);
        }

        // 5. 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", customerDtoList);        // 当前页数据
        result.put("total", resultPage.getTotal());         // 总记录数
        result.put("pages", resultPage.getPages());         // 总页数
        result.put("current", resultPage.getCurrent());     // 当前页
        result.put("size", resultPage.getSize());           // 每页大小

        return CommonResult.success(result);
    }

    @Override
    public CommonResult AssignCustomers(AssignBedDto assignBedDto) {
        String url="http://bed-service/assign/"+assignBedDto;
        CommonResult bedResult = restTemplate.postForObject(url, null, CommonResult.class);
        Customer customer=customerMapper.selectById(assignBedDto.getCustomerId());
        customer.setBedId(assignBedDto.getBedId());
        int i=customerMapper.updateById(customer);
        CommonResult result=new CommonResult(i);
        if(i<=0){
            result.setNotUpdate();
        }
        return result;
    }

    @Override
    public CommonResult addCustomer(Customer customer) {
        customer.setId(null);
        int i=customerMapper.insert(customer);
        CommonResult result = new CommonResult(customer);
        if(i<=0){
            result.setNotInserted();
        }
        return result;
    }

    @Override
    public CommonResult changeCustomerBed(Integer customerId, Integer newBedId) {
        Customer customer=customerMapper.selectById(customerId);
        customer.setBedId(newBedId);
        int i=customerMapper.updateById(customer);
        CommonResult result = new CommonResult(i);
        if(i<=0){
            result.setNotInserted();
        }
        return result;
    }

    @Override
    public CommonResult<List<CustomerQueryDto>> queryCustomersByName(String name ,Integer signal) {
        try {
            // 1. 构建查询条件
            QueryWrapper<Customer> wrapper = new QueryWrapper<>();
            wrapper.like("name", name);
            if(signal==1) {
                wrapper.ne("status", "正常退住");
                wrapper.ne("status", "死亡退住");
            }

            // 2. 查询客户
            List<Customer> customers = customerMapper.selectList(wrapper);

            // 3. 转换为DTO
            List<CustomerQueryDto> dtoList = customers.stream()
                    .map(customer -> {
                        CustomerQueryDto dto = new CustomerQueryDto();
                        BeanUtils.copyProperties(customer, dto);
                        return dto;
                    })
                    .collect(Collectors.toList());

            return CommonResult.success(dtoList);
        } catch (Exception e) {
            return CommonResult.failed("查询客户失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<String> getCustomerName(Integer id) {
        try {
            // 1. 查询客户
            Customer customer = customerMapper.selectById(id);
            if (customer == null) {
                return CommonResult.failed("客户不存在");
            }

            // 2. 返回客户名称
            return CommonResult.success(customer.getName());
        } catch (Exception e) {
            return CommonResult.failed("获取客户名称失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<List<CustomerQueryDto>> queryAllCustomers(Integer signal) {
        try {
            QueryWrapper<Customer> wrapper = new QueryWrapper<>();
            // 1. 构建查询条件
            if(signal==1) {
                wrapper.ne("status", "正常退住");
                wrapper.ne("status", "死亡退住");
            }
            // 2. 查询客户
            List<Customer> customers = customerMapper.selectList(wrapper);

            // 3. 转换为DTO
            List<CustomerQueryDto> dtoList = customers.stream()
                    .map(customer -> {
                        CustomerQueryDto dto = new CustomerQueryDto();
                        BeanUtils.copyProperties(customer, dto);
                        return dto;
                    })
                    .collect(Collectors.toList());

            return CommonResult.success(dtoList);
        } catch (Exception e) {
            return CommonResult.failed("查询客户失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult ManagerQueryCustomer(Integer page, Integer size, String isCare, String bedNumber, String customerName,Integer signal) {
        try {
            // 1. 参数校验和默认值设置
            if (page == null || page < 1) page = 1;
            if (size == null || size < 1) size = 10;

            // 2. 构建查询条件
            QueryWrapper<Customer> wrapper = new QueryWrapper<>();

            // 客户姓名模糊查询
            if (StringUtils.hasText(customerName)) {
                wrapper.like("name", customerName);
            }

            // 是否护理精确查询
            if (StringUtils.hasText(isCare)) {
                wrapper.eq("is_care", isCare);
            }
            if(signal==1) {
                wrapper.ne("status", "正常退住");
                wrapper.ne("status", "死亡退住");
            }

            // 只查询未删除的记录（如果需要）
            // wrapper.eq("is_deleted", 0);

            // 按创建时间倒序排序
            wrapper.orderByDesc("create_time");

            // 3. 执行分页查询客户基本信息
            Page<Customer> pageParam = new Page<>(page, size);
            Page<Customer> customerPage = customerMapper.selectPage(pageParam, wrapper);

            if (customerPage.getRecords().isEmpty()) {
                return CommonResult.success(new Page<>(page, size));
            }

            // 4. 获取所有护工ID和床位ID（过滤掉null值）
            List<Integer> caregiverIds = customerPage.getRecords().stream()
                    .map(Customer::getCaregiverId)
                    .filter(id -> id != null)  // 过滤掉null值
                    .distinct()
                    .collect(Collectors.toList());

            List<Integer> bedIds = customerPage.getRecords().stream()
                    .map(Customer::getBedId)
                    .distinct()
                    .collect(Collectors.toList());

            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token");

            // 5. 远程调用查询护工信息（只在有护工ID时查询）
            Map<Integer, String> caregiverNameMap;
            if (!caregiverIds.isEmpty()) {  // 只在有护工ID时进行查询
                caregiverNameMap = caregiverIds.stream()
                        .collect(Collectors.toMap(
                                id -> id,
                                id -> {
                                    CommonResult<String> result = userFeign.getUserRealName(id, token);
                                    return (result.getCode() == 200 && result.getResult() != null)
                                            ? result.getResult()
                                            : "";
                                }
                        ));
            } else {
                caregiverNameMap = new HashMap<>();
            }


            // 7. 组装DTO
            List<MangerCustomerQueryDto> dtoList = customerPage.getRecords().stream().map(customer -> {
                MangerCustomerQueryDto dto = new MangerCustomerQueryDto();
                // 复制基本属性
                BeanUtils.copyProperties(customer, dto);

                // 设置护工姓名（只在有护工ID时设置）
                if (customer.getCaregiverId() != null) {
                    dto.setCaregiverName(caregiverNameMap.getOrDefault(customer.getCaregiverId(), ""));
                } else {
                    dto.setCaregiverName("");  // 护工ID为空时，护工姓名设为空字符串
                }

                return dto;
            }).collect(Collectors.toList());

            // 8. 构建分页结果
            Page<MangerCustomerQueryDto> resultPage = new Page<>(page, size, customerPage.getTotal());
            resultPage.setRecords(dtoList);

            return CommonResult.success(resultPage);
        } catch (Exception e) {
            return CommonResult.failed("查询客户信息失败: " + e.getMessage());
        }
    }

    @Override
    public List<Customer> getCustomersByCaregiverId(Integer caregiverId) {
        // Create query wrapper to find customers by caregiver_id
        QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
        if(caregiverId==18) {
            queryWrapper.isNull("caregiver_id");
        }
        else{
            queryWrapper.eq("caregiver_id", caregiverId);
        }
        queryWrapper.ne("status","正常退住");
        queryWrapper.ne("status","死亡退住");
        // Execute query and return results
        return customerMapper.selectList(queryWrapper);
    }

    @Override
    public CommonResult updateCustomerCaregiver(Integer customerId, Integer caregiverId) {
        try {
            // 1. 查询客户是否存在
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                return CommonResult.failed("客户不存在");
            }

            // 2. 更新客户的护工ID和护理状态
            customer.setCaregiverId(caregiverId);
            customer.setIsCare("是");  // 设置为需要护理状态

            // 3. 执行更新
            int result = customerMapper.updateById(customer);
            if (result > 0) {
                return CommonResult.success("护工分配更新成功");
            } else {
                return CommonResult.failed("护工分配更新失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("更新护工分配时发生错误: " + e.getMessage());
        }
    }

    @Override
    public CommonResult deleteCustomerCaregiver(Integer customerId, Integer caregiverId) {
        try {
            // 1. 查询客户是否存在
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                return CommonResult.failed("客户不存在");
            }
// 2. 使用 UpdateWrapper 设置 null 值
            UpdateWrapper<Customer> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id", customerId)
                    .set("caregiver_id", null)
                    .set("is_care", "否");
//            // 2. 更新客户的护工ID和护理状态
//            customer.setCaregiverId(null);
//            customer.setIsCare("否");  // 设置为需要护理状态

            // 3. 执行更新
            int result = customerMapper.update(updateWrapper);
            if (result > 0) {
                return CommonResult.success("护工分配更新成功");
            } else {
                return CommonResult.failed("护工分配更新失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("更新护工分配时发生错误: " + e.getMessage());
        }
    }

    @Override
    public CommonResult listCareGiverCustomers(Integer page, Integer size,  String name,Integer signal) {
        QueryWrapper<Customer> wrapper = new QueryWrapper<>();
        if(JWTInterceptor.getCurrentUser()==18){
            System.out.println();
            if(signal==1) {
                wrapper.ne("status", "正常退住");
                wrapper.ne("status", "死亡退住");
            }
            if (StringUtils.hasText(name)) {
                wrapper.like("name", name);
            }
            wrapper.isNull("caregiver_id");

            // 3. 分页查询
            Page<Customer> pageParam = new Page<>(page, size);
            Page<Customer> resultPage = customerMapper.selectPage(pageParam, wrapper);

            // 4. 获取每个客户的入住信息和床位信息
            List<CustomerDto> customerDtoList = new ArrayList<>();
            for (Customer customer : resultPage.getRecords()) {
                CustomerDto customerDto = new CustomerDto();
                customerDto.setCustomer(customer);

                // 获取入住记录
                QueryWrapper<CheckInRecord> checkInWrapper = new QueryWrapper<>();
                checkInWrapper.eq("customer_id", customer.getId());
                CheckInRecord checkInRecord = checkInRecordMapper.selectOne(checkInWrapper);

                if (checkInRecord != null) {
                    customerDto.setCheckInTime(checkInRecord.getCheckInTime());
                    customerDto.setContractEndTime(checkInRecord.getContractEndTime());
                }
                String rawToken = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("token");
                // TODO: 调用床位服务获取床位信息
                // 如果客户有床位ID，则调用床位服务获取详细信息
                if (customer.getBedId() != null) {
                    // TODO: 实现床位服务调用
                    CommonResult result = bedFeignClient.getBedById(customer.getBedId(), rawToken);
                    if (result.getCode() == 200) {
                        BedDto bedDto = objectMapper.convertValue(result.getResult(), BedDto.class);
                        customerDto.setBedNumber(bedDto.getBedNumber());
                        customerDto.setRoomName(bedDto.getRoomName());
                        customerDto.setBuildingName(bedDto.getBuildingName());
                        customerDto.setFloorName(bedDto.getFloor());
                    }
                }
                customerDtoList.add(customerDto);
            }

            // 5. 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", customerDtoList);        // 当前页数据
            result.put("total", resultPage.getTotal());         // 总记录数
            result.put("pages", resultPage.getPages());         // 总页数
            result.put("current", resultPage.getCurrent());     // 当前页
            result.put("size", resultPage.getSize());           // 每页大小
            System.out.println(JWTInterceptor.getCurrentUser());
           System.out.println(result);
            return CommonResult.success(result);
        }
        else {
            //查询条件
            if (StringUtils.hasText(name)) {
                wrapper.like("name", name);
            }
            if(signal==1) {
                wrapper.ne("status", "正常退住");
                wrapper.ne("status", "死亡退住");
            }
            Integer userId = JWTInterceptor.getCurrentUser();
            wrapper.eq("caregiver_id", userId);

            // 3. 分页查询
            Page<Customer> pageParam = new Page<>(page, size);
            Page<Customer> resultPage = customerMapper.selectPage(pageParam, wrapper);

            // 4. 获取每个客户的入住信息和床位信息
            List<CustomerDto> customerDtoList = new ArrayList<>();
            for (Customer customer : resultPage.getRecords()) {
                CustomerDto customerDto = new CustomerDto();
                customerDto.setCustomer(customer);

                // 获取入住记录
                QueryWrapper<CheckInRecord> checkInWrapper = new QueryWrapper<>();
                checkInWrapper.eq("customer_id", customer.getId());
                CheckInRecord checkInRecord = checkInRecordMapper.selectOne(checkInWrapper);

                if (checkInRecord != null) {
                    customerDto.setCheckInTime(checkInRecord.getCheckInTime());
                    customerDto.setContractEndTime(checkInRecord.getContractEndTime());
                }
                String rawToken = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("token");
                // TODO: 调用床位服务获取床位信息
                // 如果客户有床位ID，则调用床位服务获取详细信息
                if (customer.getBedId() != null) {
                    // TODO: 实现床位服务调用
                    CommonResult result = bedFeignClient.getBedById(customer.getBedId(), rawToken);
                    if (result.getCode() == 200) {
                        BedDto bedDto = objectMapper.convertValue(result.getResult(), BedDto.class);
                        customerDto.setBedNumber(bedDto.getBedNumber());
                        customerDto.setRoomName(bedDto.getRoomName());
                        customerDto.setBuildingName(bedDto.getBuildingName());
                        customerDto.setFloorName(bedDto.getFloor());
                    }
                }
                customerDtoList.add(customerDto);
            }

            // 5. 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", customerDtoList);        // 当前页数据
            result.put("total", resultPage.getTotal());         // 总记录数
            result.put("pages", resultPage.getPages());         // 总页数
            result.put("current", resultPage.getCurrent());     // 当前页
            result.put("size", resultPage.getSize());           // 每页大小

            return CommonResult.success(result);
        }
    }

    @Override
    public CommonResult getCustomersByCaregiver(Integer caregiverId) {
        QueryWrapper<Customer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("caregiver_id", caregiverId);

        return new CommonResult(customerMapper.selectList(queryWrapper));
    }
    @Override
    public CommonResult getCustomerGenderAgeStats() {
        try {
            // 获取所有客户数据
            List<Customer> customers = customerMapper.selectList(null);

            // 统计男女人数
            long maleCount = customers.stream()
                    .filter(customer -> "男".equals(customer.getGender()))
                    .count();
            long femaleCount = customers.stream()
                    .filter(customer -> "女".equals(customer.getGender()))
                    .count();

            // 计算平均年龄
            double averageAge = customers.stream()
                    .filter(customer -> customer.getAge() != null)
                    .mapToInt(Customer::getAge)
                    .average()
                    .orElse(0.0);

            Map<String, Object> result = new HashMap<>();
            result.put("maleCount", maleCount);
            result.put("femaleCount", femaleCount);
            result.put("averageAge", Math.round(averageAge * 100.0) / 100.0); // 保留两位小数

            return CommonResult.success(result);
        } catch (Exception e) {
            return CommonResult.failed("统计失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult getCustomerAgeGroupStats() {
        try {
            // 获取所有客户数据
            List<Customer> customers = customerMapper.selectList(null);

            // 统计各年龄段人数
            long age60to69 = customers.stream()
                    .filter(customer -> customer.getAge() != null && customer.getAge() >= 60 && customer.getAge() <= 69)
                    .count();
            long age70to79 = customers.stream()
                    .filter(customer -> customer.getAge() != null && customer.getAge() >= 70 && customer.getAge() <= 79)
                    .count();
            long age80to89 = customers.stream()
                    .filter(customer -> customer.getAge() != null && customer.getAge() >= 80 && customer.getAge() <= 89)
                    .count();
            long age90plus = customers.stream()
                    .filter(customer -> customer.getAge() != null && customer.getAge() >= 90)
                    .count();

            Map<String, Object> result = new HashMap<>();
            result.put("age60to69", age60to69);
            result.put("age70to79", age70to79);
            result.put("age80to89", age80to89);
            result.put("age90plus", age90plus);

            return CommonResult.success(result);
        } catch (Exception e) {
            return CommonResult.failed("统计失败: " + e.getMessage());
        }
    }
}
