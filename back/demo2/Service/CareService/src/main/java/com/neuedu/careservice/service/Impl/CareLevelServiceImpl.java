package com.neuedu.careservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.careservice.mapper.CareLevelMapper;
import com.neuedu.careservice.service.CareLevelService;
import com.neuedu.po.care.CareLevel;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class CareLevelServiceImpl implements CareLevelService {
    @Autowired
    CareLevelMapper careLevelMapper;

    @Override
    public CommonResult getLevelList(Integer page, Integer size, String status, String levelName,Integer signal) {
        QueryWrapper<CareLevel> wrapper = new QueryWrapper<>();
        //查询条件
        if (StringUtils.hasText(levelName)) {
            wrapper.like("level_name", levelName);
        }
        if (StringUtils.hasText(status)) {
            wrapper.like("status", status);
        }
        if(signal==1) wrapper.eq("status","启用");
        wrapper.eq("is_deleted",0);
        // 3. 分页查询
        Page<CareLevel> pageParam = new Page<>(page, size);
        Page<CareLevel> resultPage = careLevelMapper.selectPage(pageParam, wrapper);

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
    public CommonResult upDateLevel(Integer id, String status) {
        CareLevel careLevel = careLevelMapper.selectById(id);
        careLevel.setStatus(status);
        careLevel.setUpdateTime(LocalDateTime.now());
        int i = careLevelMapper.updateById(careLevel);
        CommonResult result = new CommonResult(i);
        if (i < 0) {
            return result.failed("更新失败了");
        }
        return result;
    }

    @Override
    public CommonResult AddLevel(String levelName, String status) {
        CareLevel careLevel=new CareLevel();
        careLevel.setId(null);
        careLevel.setCreateTime(LocalDateTime.now());
        careLevel.setUpdateTime(LocalDateTime.now());
        careLevel.setStatus(status);
        careLevel.setLevelName(levelName);
        careLevel.setIsDeleted(0);
        int i=careLevelMapper.insert(careLevel);
        CommonResult result=new CommonResult(i);
        if (i < 0) {
            return result.failed("更新失败了");
        }
        return result;
    }

}