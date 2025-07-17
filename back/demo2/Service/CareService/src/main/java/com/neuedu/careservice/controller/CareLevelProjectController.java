package com.neuedu.careservice.controller;

import com.neuedu.careservice.service.CareLevelProjectService;
import com.neuedu.po.care.CareProject;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping
public class CareLevelProjectController {
    @Autowired
    private CareLevelProjectService careLevelProjectService;
    @RequestMapping("/associated-projects")
    public CommonResult<List<CareProject>> listAssociatedProjects(
            @RequestParam("levelId") Integer levelId) {
        return careLevelProjectService.listAssociatedProjects(levelId);
    }
    @RequestMapping("/available-projects")
    public CommonResult<List<CareProject>> listAvailableProjects(
            @RequestParam("levelId") Integer levelId,
            @RequestParam(value = "signal",defaultValue = "0") Integer signal) {
        return careLevelProjectService.listAvailableProjects(levelId,signal);
    }
    @RequestMapping("/add-projects")
    public CommonResult addAvailableProjects(
            @RequestParam("levelId") Integer levelId,
            @RequestParam("projectId")Integer projectId) {
        return careLevelProjectService.addAvailableProjects(levelId,projectId);
    }
    @RequestMapping("/remove-projects")
    public CommonResult removeProjectFromLevel(
            @RequestParam("levelId") Integer levelId,
            @RequestParam("projectId")Integer projectId) {
        return careLevelProjectService.removeProjectFromLevel(levelId,projectId);
    }





}
