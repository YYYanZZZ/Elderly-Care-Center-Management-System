package com.neuedu.careservice.service;

import com.neuedu.po.care.CareProject;
import com.neuedu.po.utils.CommonResult;

import java.util.List;

public interface CareLevelProjectService {
    CommonResult<List<CareProject>> listAssociatedProjects(Integer levelId);

    CommonResult<List<CareProject>> listAvailableProjects(Integer levelId,Integer signal);

    CommonResult addAvailableProjects(Integer levelId, Integer projectId);

    CommonResult removeProjectFromLevel(Integer levelId, Integer projectId);
}
