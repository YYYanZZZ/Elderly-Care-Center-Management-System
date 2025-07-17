package com.neuedu.careservice.service;

import com.neuedu.po.utils.CommonResult;

public interface CareLevelService {
    CommonResult getLevelList(Integer page, Integer size, String status, String levelName,Integer signal);

    CommonResult upDateLevel(Integer id, String status);

    CommonResult AddLevel(String levelName, String status);
}
