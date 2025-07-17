package com.neuedu.careservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neuedu.careservice.dto.UpdateProjectDto;
import com.neuedu.careservice.mapper.CareProjectMapper;
import com.neuedu.careservice.mapper.ClientProjectDetailMapper;
import com.neuedu.careservice.service.CareLevelService;
import com.neuedu.careservice.service.CareProjectService;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.care.CareLevel;
import com.neuedu.po.care.CareProject;
import com.neuedu.po.care.ClientProjectDetail;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CareProjectServiceImpl implements CareProjectService {
    @Autowired
    CareProjectMapper careProjectMapper;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    ClientProjectDetailMapper clientProjectDetailMapper;
    @Override
    public CommonResult ListProject(Integer page, Integer size, String status, String projectName) {
        QueryWrapper<CareProject> wrapper = new QueryWrapper<>();
        //查询条件
        if (StringUtils.hasText(projectName)) {
            wrapper.like("name", projectName);
        }
        if (StringUtils.hasText(status)) {
            wrapper.like("status", status);
        }
        wrapper.eq("is_deleted",0);
        // 3. 分页查询
        Page<CareProject> pageParam = new Page<>(page, size);
        Page<CareProject> resultPage = careProjectMapper.selectPage(pageParam, wrapper);

        // 4. 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", resultPage.getRecords());        // 当前页数据
        result.put("total", resultPage.getTotal());         // 总记录数
        result.put("pages", resultPage.getPages());         // 总页数
        result.put("current", resultPage.getCurrent());     // 当前页
        result.put("size", resultPage.getSize());           // 每页大小

        return CommonResult.success(result);
    }

    @Override
    public CommonResult upDataProject(UpdateProjectDto updateProjectDto) {
        CareProject careProject = objectMapper.convertValue(updateProjectDto, CareProject.class);
        careProject.setUpdateTime(LocalDateTime.now());
        int i=careProjectMapper.updateById(careProject);
        CommonResult result=new CommonResult<>(i);
        if(i<=0){
            return  result.failed("失败了");
        }
        return result;
    }

    @Override
    public CommonResult DeleteProject(Integer id) {
        CareProject careProject=careProjectMapper.selectById(id);
        careProject.setIsDelete(1);
        int i=careProjectMapper.updateById(careProject);
        CommonResult result=new CommonResult<>(i);
        if(i<=0)
        {
            result.failed("失败了");
        }
        return result;
    }

    @Override
    public CommonResult AddProject(UpdateProjectDto updateProjectDto) {
    CareProject careProject=objectMapper.convertValue(updateProjectDto, CareProject.class);
    careProject.setId(null);
    careProject.setIsDelete(0);
    careProject.setUpdateTime(LocalDateTime.now());
    careProject.setCreateTime(LocalDateTime.now());
        int i=careProjectMapper.insert(careProject);
        CommonResult result=new CommonResult<>(i);
        if(i<=0)
        {
            result.failed("失败了");
        }
        return result;
    }

    @Override
    public CommonResult updateOrInsertProjectQuantity(ClientProjectDetail clientProjectDetail) {
            // 查询是否存在记录
            QueryWrapper<ClientProjectDetail> wrapper = new QueryWrapper<>();
            wrapper.eq("customer_id", clientProjectDetail.getCustomerId())
                    .eq("project_id", clientProjectDetail.getProjectId());

            // 使用 selectOne 方法查询单条记录
            ClientProjectDetail existingDetail = clientProjectDetailMapper.selectOne(wrapper);

            if (existingDetail != null) {
                // 更新现有记录
                existingDetail.setQuantity(clientProjectDetail.getQuantity());
                existingDetail.setLevelId(clientProjectDetail.getLevelId());
                // 如果提供了开始日期和结束日期，也更新这些字段
                if (clientProjectDetail.getStartDate() != null) {
                    existingDetail.setStartDate(clientProjectDetail.getStartDate());
                }
                if (clientProjectDetail.getEndDate() != null) {
                    existingDetail.setEndDate(clientProjectDetail.getEndDate());
                }

                // 使用 updateById 更新记录
                int updated = clientProjectDetailMapper.updateById(existingDetail);
                if (updated > 0) {
                    return CommonResult.success("更新项目数量成功");
                } else {
                    return CommonResult.failed("更新项目数量失败");
                }
            } else {
                // 创建新记录
                ClientProjectDetail newDetail = new ClientProjectDetail();
                newDetail.setCustomerId(clientProjectDetail.getCustomerId());
                newDetail.setProjectId(clientProjectDetail.getProjectId());
                newDetail.setLevelId(clientProjectDetail.getLevelId());
                newDetail.setQuantity(clientProjectDetail.getQuantity());
                newDetail.setId(null);

                // 设置开始日期，如果没有提供则使用当前时间
                newDetail.setStartDate(clientProjectDetail.getStartDate() != null ?
                        clientProjectDetail.getStartDate() : LocalDateTime.now());

                // 设置结束日期（如果有提供）
                if (clientProjectDetail.getEndDate() != null) {
                    newDetail.setEndDate(clientProjectDetail.getEndDate());
                }

                // 使用 insert 插入新记录
                int inserted = clientProjectDetailMapper.insert(newDetail);
                if (inserted > 0) {
                    return CommonResult.success("添加项目数量成功");
                } else {
                    return CommonResult.failed("添加项目数量失败");
                }
            }
        }

    @Override
    public List<ClientProjectDetail> getProjectsByCustomerIds(List<Integer> customerIds) {
        if (customerIds == null || customerIds.isEmpty()) {
            return List.of();  // Return empty list if no customer IDs provided
        }

        // Create query wrapper to find projects by customer IDs
        QueryWrapper<ClientProjectDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("customer_id", customerIds);

        // Execute query and return results
        return clientProjectDetailMapper.selectList(queryWrapper);
    }
}
