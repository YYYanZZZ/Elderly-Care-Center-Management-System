package com.neuedu.careservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.careservice.dto.CaregiverTaskDTO;
import com.neuedu.careservice.dto.ClientProjectDetailDto;
import com.neuedu.careservice.feign.CaregiverFeign;
import com.neuedu.careservice.feign.CustomerFeign;
import com.neuedu.careservice.interceptor.JWTInterceptor;
import com.neuedu.careservice.mapper.CareProjectMapper;
import com.neuedu.careservice.mapper.ClientProjectDetailMapper;
import com.neuedu.careservice.mapper.CustomerCareConfigMapper;
import com.neuedu.careservice.mapper.NurseRecordMapper;
import com.neuedu.careservice.service.NurseRecordService;
import com.neuedu.po.Dto.NurseRecordDto;
import com.neuedu.po.care.*;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NurseRecordServiceImpl implements NurseRecordService {
    @Autowired
    private NurseRecordMapper nurseRecordMapper;

    @Autowired
    private ClientProjectDetailMapper clientProjectDetailMapper;

    @Autowired
    private CareProjectMapper careProjectMapper;
    @Autowired
    private CustomerCareConfigMapper customerCareConfigMapper;

    @Autowired
    private CustomerFeign customerFeign;
    @Autowired
    private CaregiverFeign caregiverFeign;


    @Override
    public CommonResult getNurseRecordsByCustomerId(Integer customerId, Integer page, Integer size,Integer signal) {
        try {
            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token");

            // 1. 分页查询该客户的护理记录
            Page<NurseRecord> pageParam = new Page<>(page, size);
            QueryWrapper<NurseRecord> wrapper = new QueryWrapper<>();
            wrapper.eq("customer_id", customerId);
            wrapper.eq("is_deleted", 0);
            if(signal==1) wrapper.eq("caregiver_id",JWTInterceptor.getCurrentUser());
            wrapper.orderByDesc("record_time"); // 按记录时间倒序排序
            Page<NurseRecord> recordPage = nurseRecordMapper.selectPage(pageParam, wrapper);

            if (recordPage.getRecords().isEmpty()) {
                Page<NurseRecordDto> emptyPage = new Page<>(page, size);
                emptyPage.setTotal(0);
                return CommonResult.success(emptyPage);
            }

            // 2. 获取所有项目详情ID
            List<Integer> detailIds = recordPage.getRecords().stream()
                    .map(NurseRecord::getDetailId)
                    .collect(Collectors.toList());

            // 3. 查询项目详情
            List<ClientProjectDetail> details = clientProjectDetailMapper.selectBatchIds(detailIds);
            Map<Integer, ClientProjectDetail> detailMap = details.stream()
                    .collect(Collectors.toMap(ClientProjectDetail::getId, detail -> detail));

            // 4. 获取所有项目ID
            List<Integer> projectIds = details.stream()
                    .map(ClientProjectDetail::getProjectId)
                    .collect(Collectors.toList());

//            // 5. 查询项目信息
//            List<CareProject> projects = careProjectMapper.selectBatchIds(projectIds);
//            Map<Integer, String> projectNameMap = projects.stream()
//                    .collect(Collectors.toMap(CareProject::getId, CareProject::getName));
            Map<Integer, String> projectNameMap;
            if (!projectIds.isEmpty()) {
                List<CareProject> projects = careProjectMapper.selectBatchIds(projectIds);
                projectNameMap = projects.stream()
                        .collect(Collectors.toMap(CareProject::getId, CareProject::getName));
            } else {
                projectNameMap = new HashMap<>();
            }

            // 6. 获取客户名称
            CommonResult<String> customerNameResult = customerFeign.getCustomerName(customerId, token);
            final String customerName = (customerNameResult.getCode() == 200 && customerNameResult.getResult() != null)
                    ? customerNameResult.getResult()
                    : "";

            // 7. 获取所有护工ID
            List<Integer> caregiverIds = recordPage.getRecords().stream()
                    .map(NurseRecord::getCaregiverId)
                    .distinct()
                    .collect(Collectors.toList());

//            // 8. 查询护工名称
//            Map<Integer, String> caregiverNameMap = caregiverIds.stream()
//                    .collect(Collectors.toMap(
//                            id -> id,
//                            id -> {
//                                CommonResult<String> result = caregiverFeign.getCaregiverName(id,token);
//                                return (result.getCode() == 200 && result.getResult() != null)
//                                        ? result.getResult()
//                                        : "";
//                            }
//                    ));
            // 8. 查询护工名称 - 添加空列表检查
            Map<Integer, String> caregiverNameMap;
            if (!caregiverIds.isEmpty()) {
                caregiverNameMap = caregiverIds.stream()
                        .collect(Collectors.toMap(
                                id -> id,
                                id -> {
                                    CommonResult<String> result = caregiverFeign.getCaregiverName(id,token);
                                    return (result.getCode() == 200 && result.getResult() != null)
                                            ? result.getResult()
                                            : "";
                                }
                        ));
            } else {
                caregiverNameMap = new HashMap<>();
            }
            // 9. 组装DTO
            List<NurseRecordDto> dtoList = recordPage.getRecords().stream().map(record -> {
                NurseRecordDto dto = new NurseRecordDto();
                BeanUtils.copyProperties(record, dto);

                // 设置客户名称
                dto.setCustomerName(customerName);

                // 设置护工名称
                dto.setCaregiverName(caregiverNameMap.getOrDefault(record.getCaregiverId(), ""));

                // 获取项目详情
                ClientProjectDetail detail = detailMap.get(record.getDetailId());
                if (detail != null) {
                    // 获取项目名称
                    String projectName = projectNameMap.get(detail.getProjectId());
                    dto.setProjectName(projectName);
                }

                return dto;
            }).collect(Collectors.toList());

            // 10. 构建分页结果
            Page<NurseRecordDto> resultPage = new Page<>(page, size, recordPage.getTotal());
            resultPage.setRecords(dtoList);

            return CommonResult.success(resultPage);
        } catch (Exception e) {
            return CommonResult.failed("查询护理记录失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult deleteNurseRecord(Integer recordId) {
        try {
            if (recordId == null) {
                return CommonResult.failed("护理记录ID不能为空");
            }

            // 先查询记录是否存在
            NurseRecord record = nurseRecordMapper.selectById(recordId);
            if (record == null) {
                return CommonResult.failed("护理记录不存在");
            }

            // 检查记录是否已经被删除
            if (record.getIsDeleted() == 1) {
                return CommonResult.failed("该记录已经被删除");
            }

            // 创建更新对象
            NurseRecord updateRecord = new NurseRecord();
            updateRecord.setId(recordId);
            updateRecord.setIsDeleted(1);  // 设置删除标记

            // 执行更新
            int result = nurseRecordMapper.updateById(updateRecord);
            if (result > 0) {
                return CommonResult.success("删除成功");
            } else {
                return CommonResult.failed("删除失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("删除护理记录失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult getProjectDetailsByCustomerId(Integer customerId) {
        try {

            // 1. 查询该客户的所有项目详情
            QueryWrapper<ClientProjectDetail> wrapper = new QueryWrapper<>();
            wrapper.eq("customer_id", customerId);
            wrapper.eq("is_deleted", 0);
            List<ClientProjectDetail> details = clientProjectDetailMapper.selectList(wrapper);

            if (details.isEmpty()) {
                return CommonResult.success(new ArrayList<>());
            }

            // 2. 获取所有项目ID
            List<Integer> projectIds = details.stream()
                    .map(ClientProjectDetail::getProjectId)
                    .collect(Collectors.toList());

            // 3. 查询项目信息
            Map<Integer, CareProject> projectMap;
            if (!projectIds.isEmpty()) {
                List<CareProject> projects = careProjectMapper.selectBatchIds(projectIds);
                projectMap = projects.stream()
                        .collect(Collectors.toMap(CareProject::getId, project -> project));
            } else {
                projectMap = new HashMap<>();
            }

            // 4. 转换为DTO
            List<ClientProjectDetailDto> dtoList = details.stream().map(detail -> {
                ClientProjectDetailDto dto = new ClientProjectDetailDto();
                dto.setClientProjectDetail(detail);

                CareProject project = projectMap.getOrDefault(detail.getProjectId(), null);
                if (project != null) {
                    dto.setProjectName(project.getName());
                    dto.setExecutionCycle(project.getExecutionCycle());
                    dto.setExecutionTimes(project.getExecutionTimes());

                } else {
                    dto.setProjectName("");
                    dto.setExecutionCycle("");
                    dto.setExecutionTimes("");
                }
                return dto;
            }).collect(Collectors.toList());

            return CommonResult.success(dtoList);
        } catch (Exception e) {
            return CommonResult.failed("查询客户项目信息失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult UpdateProjectDetail(Integer projectId, Integer quantity, LocalDateTime endTime) {
        ClientProjectDetail clientProjectDetail=clientProjectDetailMapper.selectById(projectId);
        clientProjectDetail.setQuantity(quantity+clientProjectDetail.getQuantity());
        clientProjectDetail.setEndDate(endTime);
        int i=clientProjectDetailMapper.updateById(clientProjectDetail);
        if(i<=0) return new CommonResult<>().failed("失败了");
        return new CommonResult<>(i);
    }

    @Override
    public CommonResult DeleteProjectDetail(Integer projectId) {
        ClientProjectDetail clientProjectDetail=clientProjectDetailMapper.selectById(projectId);
        clientProjectDetail.setIsDeleted(1);
        int i=clientProjectDetailMapper.updateById(clientProjectDetail);
        if(i<=0) return new CommonResult<>().failed("失败了");
        return new CommonResult<>(i);
    }

    @Override
    public CommonResult getUnassignedProjects(Integer customerId) {
        try {

            // 1. 查询客户已分配的项目ID
            QueryWrapper<ClientProjectDetail> wrapper = new QueryWrapper<>();
            wrapper.eq("customer_id", customerId);
            wrapper.eq("is_deleted", 0);
            wrapper.select("project_id");  // 只查询project_id字段
            List<ClientProjectDetail> assignedDetails = clientProjectDetailMapper.selectList(wrapper);

            // 获取已分配的项目ID列表
            List<Integer> assignedProjectIds = assignedDetails.stream()
                    .map(ClientProjectDetail::getProjectId)
                    .collect(Collectors.toList());


            // 2. 查询所有未分配的项目
            QueryWrapper<CareProject> projectWrapper = new QueryWrapper<>();
            if (!assignedProjectIds.isEmpty()) {
                projectWrapper.notIn("id", assignedProjectIds);
            }
            projectWrapper.eq("is_deleted", 0);  // 只查询未删除的项目
            projectWrapper.orderByDesc("create_time");  // 按创建时间倒序排序

            List<CareProject> unassignedProjects = careProjectMapper.selectList(projectWrapper);

            return CommonResult.success(unassignedProjects);
        } catch (Exception e) {
            return CommonResult.failed("查询未分配项目失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public CommonResult purchaseCareProject(Integer customerId, ClientProjectDetail projectDetail) {
        try {

            // 1. 检查客户护理级别是否配置
            QueryWrapper<CustomerCareConfig> levelWrapper = new QueryWrapper<>();
            levelWrapper.eq("customer_id", customerId);
            CustomerCareConfig careLevel = customerCareConfigMapper.selectOne(levelWrapper);

            if (careLevel == null) {
                return CommonResult.failed("请先配置客户护理级别");
            }

            // 2. 设置项目详情信息
            projectDetail.setCustomerId(customerId);
            projectDetail.setId(null);
            projectDetail.setLevelId(careLevel.getLevelId());  // 设置护理级别ID
            projectDetail.setIsDeleted(0);

            // 3. 保存项目详情
            int result = clientProjectDetailMapper.insert(projectDetail);
            if (result > 0) {
                return CommonResult.success("护理项目购买成功");
            } else {
                return CommonResult.failed("护理项目购买失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("购买护理项目失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public CommonResult addNurseRecord(NurseRecord nurseRecord) {
        nurseRecord.setId(null);
        nurseRecord.setIsDeleted(0);
        nurseRecord.setCaregiverId(JWTInterceptor.getCurrentUser());
        int i=nurseRecordMapper.insert(nurseRecord);
        ClientProjectDetail clientProjectDetail=clientProjectDetailMapper.selectById(nurseRecord.getDetailId());
        clientProjectDetail.setQuantity(clientProjectDetail.getQuantity()-nurseRecord.getQuantity());
        int j=clientProjectDetailMapper.updateById(clientProjectDetail);
        if(j<=0) return new CommonResult<>(i);
        if(i<=0) return new CommonResult<>(i);
        return new CommonResult<>(j);
    }

//    @Override
//    public CommonResult<List<CaregiverTaskDTO>> getCaregiverTasks() {
//        try {
//            Integer caregiverId = JWTInterceptor.getCurrentUser();
//            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
//                    .getRequest().getHeader("token");
//
//            // 1. 获取护工负责的客户列表
//            List<Customer> customers = customerFeign.getCustomersByCaregiverId(caregiverId, token);
//            if (customers == null || customers.isEmpty()) {
//                return CommonResult.success(new ArrayList<>());
//            }
//
//            // 2. 获取客户ID列表并创建客户ID到客户名的映射
//            Map<Integer, String> customerNameMap = customers.stream()
//                    .collect(Collectors.toMap(
//                            Customer::getId,
//                            Customer::getName
//                    ));
//
//            List<Integer> customerIds = new ArrayList<>(customerNameMap.keySet());
//
//            // 3. 查询这些客户的项目明细
//            QueryWrapper<ClientProjectDetail> wrapper = new QueryWrapper<>();
//            wrapper.in("customer_id", customerIds);
//            wrapper.eq("is_deleted", 0);
//            List<ClientProjectDetail> details = clientProjectDetailMapper.selectList(wrapper);
//
//            if (details.isEmpty()) {
//                return CommonResult.success(new ArrayList<>());
//            }
//
//            // 4. 获取所有项目ID
//            List<Integer> projectIds = details.stream()
//                    .map(ClientProjectDetail::getProjectId)
//                    .distinct()
//                    .collect(Collectors.toList());
//
//            // 5. 查询项目信息并创建项目映射
//            Map<Integer, CareProject> projectMap;
//            if (!projectIds.isEmpty()) {
//                List<CareProject> projects = careProjectMapper.selectBatchIds(projectIds);
//                projectMap = projects.stream()
//                        .collect(Collectors.toMap(CareProject::getId, project -> project));
//            } else {
//                projectMap = new HashMap<>();
//            }
//
//            // 6. 获取所有项目详情ID
//            List<Integer> detailIds = details.stream()
//                    .map(ClientProjectDetail::getId)
//                    .collect(Collectors.toList());
//
//            // 7. 查询每个客户每个项目的最近护理记录
//            Map<Integer, LocalDateTime> lastCareTimeMap = new HashMap<>();
//            if (!detailIds.isEmpty()) {
//                QueryWrapper<NurseRecord> recordWrapper = new QueryWrapper<>();
//                recordWrapper.in("detail_id", detailIds);
//                recordWrapper.eq("is_deleted", 0);
//                recordWrapper.orderByDesc("care_start_time");
//
//                List<NurseRecord> records = nurseRecordMapper.selectList(recordWrapper);
//
//                // 按detail_id分组，取每个detail_id的最新记录
//                Map<Integer, List<NurseRecord>> recordsByDetail = records.stream()
//                        .collect(Collectors.groupingBy(NurseRecord::getDetailId));
//
//                recordsByDetail.forEach((detailId, recordList) -> {
//                    if (!recordList.isEmpty()) {
//                        lastCareTimeMap.put(detailId, recordList.get(0).getCareStartTime());
//                    }
//                });
//            }
//
//            // 8. 组装最终结果
//            List<CaregiverTaskDTO> result = details.stream()
//                    .map(detail -> {
//                        CaregiverTaskDTO dto = new CaregiverTaskDTO();
//
//                        // 设置基本信息
//                        dto.setCustomerId(detail.getCustomerId());
//                        dto.setCustomerName(customerNameMap.getOrDefault(detail.getCustomerId(), ""));
//                        dto.setProjectId(detail.getProjectId());
//                        dto.setDetailId(detail.getId());
//
//                        // 设置项目信息
//                        CareProject project = projectMap.get(detail.getProjectId());
//                        if (project != null) {
//                            dto.setProjectName(project.getName());
//                            dto.setExecutionCycle(project.getExecutionCycle());
//                            dto.setExecutionTimes(project.getExecutionTimes());
//                        } else {
//                            dto.setProjectName("");
//                            dto.setExecutionCycle("");
//                            dto.setExecutionTimes("");
//                        }
//
//                        // 设置上次护理时间
//                        LocalDateTime lastCareTime = lastCareTimeMap.get(detail.getId());
//                        dto.setLastCareTime(lastCareTime);
//
//                        // 判断是否需要护理
//                        boolean needCare = false;
//                        String careStatus = "";
//
//                        if (lastCareTime == null) {
//                            // 没有护理记录，提示今天应该进行护理
//                            needCare = true;
//                            careStatus = "今天应该进行护理";
//                        } else {
//                            // 根据执行周期判断是否需要护理
//                            LocalDateTime now = LocalDateTime.now();
//                            long hoursDiff = java.time.Duration.between(lastCareTime, now).toHours();
//
//                            if (project != null) {
//                                String cycle = project.getExecutionCycle();
//                                if ("每小时".equals(cycle) && hoursDiff >= 1) {
//                                    needCare = true;
//                                    careStatus = "距离上次护理已超过1小时，需要护理";
//                                } else if ("每天".equals(cycle) && hoursDiff >= 24) {
//                                    needCare = true;
//                                    careStatus = "距离上次护理已超过24小时，需要护理";
//                                } else if ("每周".equals(cycle) && hoursDiff >= 168) { // 7 * 24 = 168小时
//                                    needCare = true;
//                                    careStatus = "距离上次护理已超过一周，需要护理";
//                                } else {
//                                    careStatus = "护理时间正常";
//                                }
//                            }
//                        }
//
//                        dto.setNeedCare(needCare);
//                        dto.setCareStatus(careStatus);
//
//                        return dto;
//                    })
//                    .collect(Collectors.toList());
//
//            return CommonResult.success(result);
//        } catch (Exception e) {
//            return CommonResult.failed("获取护工任务列表失败: " + e.getMessage());
//        }
//    }
@Override
public CommonResult<List<CaregiverTaskDTO>> getCaregiverTasks() {
    try {
        Integer caregiverId = JWTInterceptor.getCurrentUser();
        String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getHeader("token");

        System.out.println("=== 调试信息开始 ===");
        System.out.println("护工ID: " + caregiverId);
        System.out.println("Token: " + token);

        // 1. 获取护工负责的客户列表
        List<Customer> customers = customerFeign.getCustomersByCaregiverId(caregiverId, token);
        System.out.println("步骤1 - 获取到的客户列表数量: " + (customers != null ? customers.size() : "null"));
        if (customers != null && !customers.isEmpty()) {
            System.out.println("客户列表详情:");
            customers.forEach(customer -> {
                System.out.println("  客户ID: " + customer.getId() + ", 姓名: " + customer.getName() + ", 状态: " + customer.getStatus());
            });
        }

        if (customers == null || customers.isEmpty()) {
            System.out.println("步骤1 - 客户列表为空，直接返回");
            return CommonResult.success(new ArrayList<>());
        }

        // 2. 过滤出状态为'在住'的客户
        List<Customer> activeCustomers = customers.stream()
                .filter(customer -> "在住".equals(customer.getStatus()))
                .collect(Collectors.toList());

        System.out.println("步骤2 - 过滤后'在住'状态的客户数量: " + activeCustomers.size());
        if (!activeCustomers.isEmpty()) {
            System.out.println("在住客户详情:");
            activeCustomers.forEach(customer -> {
                System.out.println("  客户ID: " + customer.getId() + ", 姓名: " + customer.getName() + ", 状态: " + customer.getStatus());
            });
        }

        if (activeCustomers.isEmpty()) {
            System.out.println("步骤2 - 没有在住状态的客户，直接返回");
            return CommonResult.success(new ArrayList<>());
        }

        // 3. 获取客户ID列表并创建客户ID到客户名的映射
        Map<Integer, String> customerNameMap = activeCustomers.stream()
                .collect(Collectors.toMap(
                        Customer::getId,
                        Customer::getName
                ));

        List<Integer> customerIds = new ArrayList<>(customerNameMap.keySet());
        System.out.println("步骤3 - 客户ID列表: " + customerIds);

        // 4. 查询这些客户的项目明细
        QueryWrapper<ClientProjectDetail> wrapper = new QueryWrapper<>();
        wrapper.in("customer_id", customerIds);
        wrapper.eq("is_deleted", 0);
        List<ClientProjectDetail> details = clientProjectDetailMapper.selectList(wrapper);

        System.out.println("步骤4 - 查询到的项目明细数量: " + details.size());
        if (!details.isEmpty()) {
            System.out.println("项目明细详情:");
            details.forEach(detail -> {
                System.out.println("  项目详情ID: " + detail.getId() +
                        ", 客户ID: " + detail.getCustomerId() +
                        ", 项目ID: " + detail.getProjectId() +
                        ", 数量: " + detail.getQuantity() +
                        ", 截止日期: " + detail.getEndDate() +
                        ", 是否删除: " + detail.getIsDeleted());
            });
        }

        if (details.isEmpty()) {
            System.out.println("步骤4 - 项目明细为空，直接返回");
            return CommonResult.success(new ArrayList<>());
        }

        // 5. 过滤项目明细：检查数量和截止日期
        LocalDateTime now = LocalDateTime.now();
        System.out.println("步骤5 - 当前时间: " + now);

        List<ClientProjectDetail> validDetails = details.stream()
                .filter(detail -> {
                    // 检查数量是否大于0
                    if (detail.getQuantity() == null || detail.getQuantity() <= 0) {
                        System.out.println("  过滤掉项目详情ID " + detail.getId() + " - 数量无效: " + detail.getQuantity());
                        return false;
                    }

                    // 检查截止日期是否晚于今天
                    if (detail.getEndDate() != null && detail.getEndDate().isBefore(now)) {
                        System.out.println("  过滤掉项目详情ID " + detail.getId() + " - 截止日期已过期: " + detail.getEndDate());
                        return false;
                    }

                    System.out.println("  保留项目详情ID " + detail.getId() + " - 数量: " + detail.getQuantity() + ", 截止日期: " + detail.getEndDate());
                    return true;
                })
                .collect(Collectors.toList());

        System.out.println("步骤5 - 过滤后有效的项目明细数量: " + validDetails.size());

        if (validDetails.isEmpty()) {
            System.out.println("步骤5 - 过滤后没有有效的项目明细，直接返回");
            return CommonResult.success(new ArrayList<>());
        }

        // 6. 获取所有项目ID
        List<Integer> projectIds = validDetails.stream()
                .map(ClientProjectDetail::getProjectId)
                .distinct()
                .collect(Collectors.toList());
        System.out.println("步骤6 - 项目ID列表: " + projectIds);

        // 7. 查询项目信息并创建项目映射
        Map<Integer, CareProject> projectMap;
        if (!projectIds.isEmpty()) {
            List<CareProject> projects = careProjectMapper.selectBatchIds(projectIds);
            System.out.println("步骤7 - 查询到的项目数量: " + projects.size());
            projectMap = projects.stream()
                    .collect(Collectors.toMap(CareProject::getId, project -> project));
        } else {
            projectMap = new HashMap<>();
            System.out.println("步骤7 - 项目ID列表为空，使用空映射");
        }

        // 8. 获取所有项目详情ID
        List<Integer> detailIds = validDetails.stream()
                .map(ClientProjectDetail::getId)
                .collect(Collectors.toList());
        System.out.println("步骤8 - 项目详情ID列表: " + detailIds);

        // 9. 查询每个客户每个项目的最近护理记录
        Map<Integer, LocalDateTime> lastCareTimeMap = new HashMap<>();
        if (!detailIds.isEmpty()) {
            QueryWrapper<NurseRecord> recordWrapper = new QueryWrapper<>();
            recordWrapper.in("detail_id", detailIds);
            recordWrapper.eq("is_deleted", 0);
            recordWrapper.orderByDesc("care_start_time");

            List<NurseRecord> records = nurseRecordMapper.selectList(recordWrapper);
            System.out.println("步骤9 - 查询到的护理记录数量: " + records.size());

            // 按detail_id分组，取每个detail_id的最新记录
            Map<Integer, List<NurseRecord>> recordsByDetail = records.stream()
                    .collect(Collectors.groupingBy(NurseRecord::getDetailId));

            recordsByDetail.forEach((detailId, recordList) -> {
                if (!recordList.isEmpty()) {
                    lastCareTimeMap.put(detailId, recordList.get(0).getCareStartTime());
                    System.out.println("  项目详情ID " + detailId + " 的最近护理时间: " + recordList.get(0).getCareStartTime());
                }
            });
        } else {
            System.out.println("步骤9 - 项目详情ID列表为空，跳过护理记录查询");
        }

        // 10. 组装最终结果
        List<CaregiverTaskDTO> result = validDetails.stream()
                .map(detail -> {
                    CaregiverTaskDTO dto = new CaregiverTaskDTO();

                    // 设置基本信息
                    dto.setCustomerId(detail.getCustomerId());
                    dto.setCustomerName(customerNameMap.getOrDefault(detail.getCustomerId(), ""));
                    dto.setProjectId(detail.getProjectId());
                    dto.setDetailId(detail.getId());

                    // 设置项目信息
                    CareProject project = projectMap.get(detail.getProjectId());
                    if (project != null) {
                        dto.setProjectName(project.getName());
                        dto.setExecutionCycle(project.getExecutionCycle());
                        dto.setExecutionTimes(project.getExecutionTimes());
                    } else {
                        dto.setProjectName("");
                        dto.setExecutionCycle("");
                        dto.setExecutionTimes("");
                    }

                    // 设置上次护理时间
                    LocalDateTime lastCareTime = lastCareTimeMap.get(detail.getId());
                    dto.setLastCareTime(lastCareTime);

                    // 判断是否需要护理
                    boolean needCare = false;
                    String careStatus = "";

                    if (lastCareTime == null) {
                        // 没有护理记录，提示今天应该进行护理
                        needCare = true;
                        careStatus = "今天应该进行护理";
                    } else {
                        // 根据执行周期判断是否需要护理
                        long hoursDiff = java.time.Duration.between(lastCareTime, now).toHours();

                        if (project != null) {
                            String cycle = project.getExecutionCycle();
                            if ("每小时".equals(cycle) && hoursDiff >= 1) {
                                needCare = true;
                                careStatus = "距离上次护理已超过1小时，需要护理";
                            } else if ("每天".equals(cycle) && hoursDiff >= 24) {
                                needCare = true;
                                careStatus = "距离上次护理已超过24小时，需要护理";
                            } else if ("每周".equals(cycle) && hoursDiff >= 168) { // 7 * 24 = 168小时
                                needCare = true;
                                careStatus = "距离上次护理已超过一周，需要护理";
                            } else {
                                careStatus = "护理时间正常";
                            }
                        }
                    }

                    dto.setNeedCare(needCare);
                    dto.setCareStatus(careStatus);

                    return dto;
                })
                .collect(Collectors.toList());

        System.out.println("步骤10 - 最终结果数量: " + result.size());
        System.out.println("=== 调试信息结束 ===");

        return CommonResult.success(result);
    } catch (Exception e) {
        System.out.println("=== 异常信息 ===");
        System.out.println("异常: " + e.getMessage());
        e.printStackTrace();
        return CommonResult.failed("获取护工任务列表失败: " + e.getMessage());
    }
}

}


