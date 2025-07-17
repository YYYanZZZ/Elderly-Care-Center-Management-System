package com.neuedu.careservice.controller;

import com.neuedu.careservice.service.CareLevelService;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping
public class CareLevelController {
    @Autowired
    private CareLevelService careLevelService;
    @RequestMapping("/list-level")
    public CommonResult ListCareLevel (@RequestParam(value = "page", defaultValue = "1") Integer page,
    @RequestParam(value = "size", defaultValue = "10") Integer size,
    @RequestParam(value = "status", required = false) String status,
    @RequestParam(value = "levelName", required = false) String levelName,
                                       @RequestParam(value = "signal",defaultValue = "0") Integer signal)
    {
        return careLevelService.getLevelList(page, size, status, levelName,signal);
    }
    @RequestMapping("/updatelevel")
    public CommonResult upDateLevel (@RequestParam(value = "id") Integer id,
                                     @RequestParam(value = "status") String status)
    {
        return careLevelService.upDateLevel(id,status);
    }
    @RequestMapping("/addlevel")
    public CommonResult AddLevel (@RequestParam(value = "levelName") String levelName,
                                     @RequestParam(value = "status") String status)
    {
        return careLevelService.AddLevel(levelName,status);
    }
}
