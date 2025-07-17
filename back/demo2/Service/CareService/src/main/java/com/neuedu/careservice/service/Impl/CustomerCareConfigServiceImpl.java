package com.neuedu.careservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.careservice.feign.CustomerFeign;
import com.neuedu.careservice.mapper.*;
import com.neuedu.careservice.service.CareLevelService;
import com.neuedu.careservice.service.CustomerCareConfigService;
import com.neuedu.po.Dto.CustomerCareConfigDto;
import com.neuedu.po.Dto.CustomerQueryDto;
import com.neuedu.po.care.*;
import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerCareConfigServiceImpl implements CustomerCareConfigService {
    @Autowired
    private CustomerCareConfigMapper customerCareConfigMapper;

    @Autowired
    private CareLevelMapper careLevelMapper;
    @Autowired
    CustomerFeign customerFeign;
    @Autowired
    ClientAdditionProjectMapper clientAdditionProjectMapper;
    @Autowired
    CareProjectMapper careProjectMapper;
    @Autowired
    ClientProjectDetailMapper clientProjectDetailMapper;
    @Override
    public CommonResult listCustomerConfigs(Integer page, Integer size, String name,Integer signal) {
//
        try {
            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token");

            // 1. 获取所有客户或按名称筛选的客户
            CommonResult<List<CustomerQueryDto>> customerResult;
            if (StringUtils.hasText(name)) {
                customerResult = customerFeign.queryCustomersByName(name,signal, token);
            } else {
                customerResult = customerFeign.queryAllCustomers(signal,token);  // 使用null获取所有客户
            }

            if (customerResult.getCode() != 200 || customerResult.getResult() == null) {
                return CommonResult.failed("获取客户信息失败");
            }

            List<CustomerQueryDto> customers = customerResult.getResult();

            // 2. 获取所有客户的护理配置
            List<Integer> customerIds = customers.stream()
                    .map(CustomerQueryDto::getId)
                    .collect(Collectors.toList());

            QueryWrapper<CustomerCareConfig> wrapper = new QueryWrapper<>();
            wrapper.in("customer_id", customerIds);
            List<CustomerCareConfig> configs = customerCareConfigMapper.selectList(wrapper);

            // 3. 创建客户ID到护理配置的映射
            Map<Integer, CustomerCareConfig> configMap = configs.stream()
                    .collect(Collectors.toMap(CustomerCareConfig::getCustomerId, config -> config));

            // 4. 获取所有护理级别ID
            List<Integer> levelIds = configs.stream()
                    .map(CustomerCareConfig::getLevelId)
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());

            // 5. 查询护理级别信息
            final Map<Integer, String> levelNameMap = new HashMap<>();
            if (!levelIds.isEmpty()) {
                List<CareLevel> careLevels = careLevelMapper.selectBatchIds(levelIds);
                levelNameMap.putAll(careLevels.stream()
                        .collect(Collectors.toMap(CareLevel::getId, CareLevel::getLevelName)));
            }

            // 6. 转换为DTO
            List<CustomerCareConfigDto> dtoList = customers.stream()
                    .map(customer -> {
                        CustomerCareConfigDto dto = new CustomerCareConfigDto();
                        CustomerCareConfig config = configMap.get(customer.getId());

                        if (config != null) {
                            // 如果有护理配置，设置配置信息
                            dto.setId(config.getId());
                            dto.setCustomerId(config.getCustomerId());
                            dto.setLevelId(config.getLevelId());
                            dto.setStartDate(config.getStartDate());
                            dto.setEndDate(config.getEndDate());

                            // 设置护理级别名称
                            if (config.getLevelId() != null) {
                                dto.setCareLevelName(levelNameMap.get(config.getLevelId()));
                            }
                        } else {
                            // 如果没有护理配置，只设置客户ID
                            dto.setCustomerId(customer.getId());
                        }

                        // 设置客户名称
                        dto.setCustomerName(customer.getName());

                        return dto;
                    })
                    .collect(Collectors.toList());

            // 7. 手动实现分页
            int start = (page - 1) * size;
            int end = Math.min(start + size, dtoList.size());
            List<CustomerCareConfigDto> pagedList = dtoList.subList(start, end);

            // 8. 构建返回结果
            Page<CustomerCareConfigDto> resultPage = new Page<>(page, size, dtoList.size());
            resultPage.setRecords(pagedList);

            return CommonResult.success(resultPage);
        } catch (Exception e) {
            return CommonResult.failed("查询客户护理配置失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult updateOrSaveCustomerConfig(CustomerCareConfigDto configDto) {
        try {
            // 1. 检查客户ID和护理级别ID是否有效
            if (configDto.getCustomerId() == null || configDto.getLevelId() == null) {
                return CommonResult.failed("客户ID和护理级别ID不能为空");
            }

            // 2. 查询是否已存在该客户的护理配置
            QueryWrapper<CustomerCareConfig> wrapper = new QueryWrapper<>();
            wrapper.eq("customer_id", configDto.getCustomerId());
            CustomerCareConfig existingConfig = customerCareConfigMapper.selectOne(wrapper);

            CustomerCareConfig config = new CustomerCareConfig();
            BeanUtils.copyProperties(configDto, config);

            if (existingConfig != null) {
                // 3. 如果存在，先删除该客户的所有项目细节
                QueryWrapper<ClientProjectDetail> detailWrapper = new QueryWrapper<>();
                detailWrapper.eq("customer_id", configDto.getCustomerId())
                        .isNotNull("level_id");
                clientProjectDetailMapper.delete(detailWrapper);

                // 3. 如果存在，更新配置
                config.setId(existingConfig.getId());
                int result = customerCareConfigMapper.updateById(config);
                if (result > 0) {
                    return CommonResult.success("更新客户护理配置成功");
                } else {
                    return CommonResult.failed("更新客户护理配置失败");
                }
            } else {
                // 4. 如果不存在，新增配置
                config.setCreateTime(LocalDateTime.now());
                int result = customerCareConfigMapper.insert(config);
                if (result > 0) {
                    return CommonResult.success("新增客户护理配置成功");
                } else {
                    return CommonResult.failed("新增客户护理配置失败");
                }
            }
        } catch (Exception e) {
            return CommonResult.failed("操作客户护理配置失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult addClientAdditionProject(ClientAdditionProject clientAdditionProject) {
        clientAdditionProject.setCreateTime(LocalDateTime.now());
        // 设置初始状态为"进行中"
        clientAdditionProject.setStatus("启用");
        clientAdditionProject.setId(null);
        int i=clientAdditionProjectMapper.insert(clientAdditionProject);
        CommonResult result=new CommonResult<>(i);
        // 保存额外项目信息
        if(i<=0) return result.failed("失败了");

        return result;
    }

    @Override
    public CommonResult listAdditionalProject(Integer customerId, Integer page, Integer size) {
//        QueryWrapper<ClientAdditionProject> wrapper = new QueryWrapper<>();
//        wrapper.eq("customer_id",customerId);
//        // 3. 分页查询
//        Page<ClientAdditionProject> pageParam = new Page<>(page, size);
//        Page<ClientAdditionProject> resultPage = clientAdditionProjectMapper.selectPage(pageParam, wrapper);
//
//        // 4. 构建返回结果
//        Map<String, Object> result = new HashMap<>();
//        result.put("list", resultPage.getRecords());        // 当前页数据
//        result.put("total", resultPage.getTotal());         // 总记录数
//        result.put("pages", resultPage.getPages());         // 总页数
//        result.put("current", resultPage.getCurrent());     // 当前页
//        result.put("size", resultPage.getSize());           // 每页大小
//
//        return CommonResult.success(result);
        QueryWrapper<ClientAdditionProject> wrapper = new QueryWrapper<>();
        wrapper.eq("customer_id", customerId);

        // 2. 分页查询
        Page<ClientAdditionProject> pageParam = new Page<>(page, size);
        Page<ClientAdditionProject> resultPage = clientAdditionProjectMapper.selectPage(pageParam, wrapper);

        // 3. 获取所有项目ID
        List<Integer> projectIds = resultPage.getRecords().stream()
                .map(ClientAdditionProject::getProjectId)
                .collect(Collectors.toList());

        // 4. 查询项目详情
        Map<Integer, CareProject> projectMap;
        if (!projectIds.isEmpty()) {
            List<CareProject> projects = careProjectMapper.selectBatchIds(projectIds);
            projectMap = projects.stream()
                    .collect(Collectors.toMap(CareProject::getId, project -> project));
        } else {
            projectMap = new HashMap<>();
        }

        // 5. 构建返回结果，包含项目名称和价格
        List<Map<String, Object>> enrichedRecords = resultPage.getRecords().stream()
                .map(record -> {
                    Map<String, Object> enrichedRecord = new HashMap<>();
                    enrichedRecord.put("id", record.getId());
                    enrichedRecord.put("customerId", record.getCustomerId());
                    enrichedRecord.put("projectId", record.getProjectId());
                    enrichedRecord.put("status", record.getStatus());
                    enrichedRecord.put("createTime", record.getCreateTime());
                    enrichedRecord.put("quantity",record.getQuantity());

                    // 添加项目名称和价格信息
                    CareProject project = projectMap.get(record.getProjectId());
                    if (project != null) {
                        enrichedRecord.put("projectName", project.getName());
                        enrichedRecord.put("projectPrice", project.getPrice());
                    }

                    return enrichedRecord;
                })
                .collect(Collectors.toList());

        // 6. 构建最终返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", enrichedRecords);        // 当前页数据（包含项目名称和价格）
        result.put("total", resultPage.getTotal()); // 总记录数
        result.put("pages", resultPage.getPages()); // 总页数
        result.put("current", resultPage.getCurrent()); // 当前页
        result.put("size", resultPage.getSize());   // 每页大小

        return CommonResult.success(result);
    }

    @Override
    public CommonResult deleteAdditionalProject(Integer id) {
        int i=clientAdditionProjectMapper.deleteById(id);
        CommonResult commonResult=new CommonResult(i);
        if(i<=0) commonResult.failed("失败了");
        return  commonResult;
    }

    @Override
    public CommonResult deleteLevel(Integer customerId) {
        QueryWrapper<CustomerCareConfig> wrapper=new QueryWrapper<>();
        wrapper.eq("customer_id",customerId);
        CustomerCareConfig customerCareConfig=customerCareConfigMapper.selectOne(wrapper);
        int i=customerCareConfigMapper.deleteById(customerCareConfig);
        CommonResult commonResult=new CommonResult(i);
        if(i<=0) commonResult.failed("失败了");
        return  commonResult;
    }

}
