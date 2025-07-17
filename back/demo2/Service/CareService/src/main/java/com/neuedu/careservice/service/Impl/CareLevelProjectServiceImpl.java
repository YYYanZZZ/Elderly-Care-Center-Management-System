package com.neuedu.careservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.neuedu.careservice.mapper.CareLevelProjectMapper;
import com.neuedu.careservice.mapper.CareProjectMapper;
import com.neuedu.careservice.service.CareLevelProjectService;
import com.neuedu.po.care.CareLevelProject;
import com.neuedu.po.care.CareProject;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CareLevelProjectServiceImpl implements CareLevelProjectService {
    @Autowired
    CareLevelProjectMapper careLevelProjectMapper;
    @Autowired
    CareProjectMapper careProjectMapper;
    @Override
    public CommonResult<List<CareProject>> listAssociatedProjects(Integer levelId) {
        try {
            // 第一步：查询护理级别-项目关联表
            QueryWrapper<CareLevelProject> wrapper = new QueryWrapper<>();
            wrapper.eq("level_id", levelId);
            List<CareLevelProject> associations = careLevelProjectMapper.selectList(wrapper);

            // 第二步：获取所有关联的护理项目详情
            List<CareProject> projects = careProjectMapper.selectBatchIds(
                    associations.stream()
                            .map(CareLevelProject::getProjectId)
                            .toList()
            );

            return CommonResult.success(projects);
        } catch (Exception e) {
            return CommonResult.failed("获取关联项目失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult<List<CareProject>> listAvailableProjects(Integer levelId,Integer signal) {
        try {
            // 1. 获取已关联的项目ID列表
            QueryWrapper<CareLevelProject> wrapper = new QueryWrapper<>();
            wrapper.eq("level_id", levelId);

            List<CareLevelProject> associations = careLevelProjectMapper.selectList(wrapper);
            List<Integer> associatedProjectIds = associations.stream()
                    .map(CareLevelProject::getProjectId)
                    .collect(Collectors.toList());

            // 2. 查询所有护理项目，添加 is_deleted = 0 的条件
            QueryWrapper<CareProject> projectWrapper = new QueryWrapper<>();
            projectWrapper.eq("is_deleted", 0); // 只查询未删除的项目
            List<CareProject> allProjects = careProjectMapper.selectList(projectWrapper);

            // 3. 过滤出未关联的项目
            List<CareProject> availableProjects = allProjects.stream()
                    .filter(project -> !associatedProjectIds.contains(project.getId()))
                    .filter(project -> signal == 1 ? "启用".equals(project.getStatus()) : true)
                    .collect(Collectors.toList());

            return CommonResult.success(availableProjects);
        } catch (Exception e) {
            return CommonResult.failed("获取可添加项目失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult addAvailableProjects(Integer levelId, Integer projectId) {
        try {
            // 1. 检查是否已经关联
            QueryWrapper<CareLevelProject> checkWrapper = new QueryWrapper<>();
            checkWrapper.eq("level_id", levelId)
                    .eq("project_id", projectId);
            Long count = careLevelProjectMapper.selectCount(checkWrapper);
            if (count > 0) {
                return CommonResult.failed("该项目已经关联到该护理级别");
            }

            // 2. 创建新的关联记录
            CareLevelProject levelProject = new CareLevelProject();
            levelProject.setLevelId(levelId);
            levelProject.setProjectId(projectId);
            levelProject.setCreateTime(LocalDateTime.now());

            // 3. 保存关联记录
            int result = careLevelProjectMapper.insert(levelProject);
            if (result > 0) {
                return CommonResult.success("添加项目成功");
            } else {
                return CommonResult.failed("添加项目失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("添加项目失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult removeProjectFromLevel(Integer levelId, Integer projectId) {
        try {
            // 1. 检查关联是否存在
            QueryWrapper<CareLevelProject> checkWrapper = new QueryWrapper<>();
            checkWrapper.eq("level_id", levelId)
                    .eq("project_id", projectId);
            Long count = careLevelProjectMapper.selectCount(checkWrapper);
            if (count == 0) {
                return CommonResult.failed("该项目未关联到该护理级别");
            }

            // 2. 删除关联记录
            int result = careLevelProjectMapper.delete(checkWrapper);
            if (result > 0) {
                return CommonResult.success("移除项目成功");
            } else {
                return CommonResult.failed("移除项目失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("移除项目失败: " + e.getMessage());
        }
    }
}
