package com.neuedu.foodservice.controller;

import com.neuedu.foodservice.service.CycleService;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class CycleController {
    @Autowired
    private CycleService cycleService;
    @RequestMapping("/cycle-list")
    public CommonResult listApplies() {
        return cycleService.listCycles();
    }
    @RequestMapping("/cycle-detail")
    public CommonResult CycleDetail(@RequestParam("cycleId") Integer cycleId){
        return cycleService.CycleDetail(cycleId);
    }
    @RequestMapping("/cycle-foods")
    public CommonResult getFoodsByCycleAndDayAndCategory(
            @RequestParam("cycleId") Integer cycleId,
            @RequestParam("weekDay") String weekDay,
            @RequestParam("category") String category){
        return cycleService.getFoodsByCycleAndDayAndCategory(cycleId, weekDay, category);
    }
    @RequestMapping("/delete-cycle-diet-detail")
    public CommonResult deleteCycleDietDetail(@RequestParam("detailId") Integer detailId){
        return cycleService.deleteCycleDietDetail(detailId);
    }
    @RequestMapping("/cycle-foods-available")
    public CommonResult getAvailableFoods(
            @RequestParam("cycleId") Integer cycleId,
            @RequestParam("weekDay") String weekDay,
            @RequestParam("category") String category) {
        return cycleService.getAvailableFoods(cycleId, weekDay, category);
    }
    @RequestMapping("/add-cycle-diet-detail")
    public CommonResult addCycleDietDetail(
            @RequestParam("cycleId") Integer cycleId,
            @RequestParam("foodId") Integer foodId,
            @RequestParam("weekDay") String weekDay,
            @RequestParam("category") String category,
            @RequestParam(value = "remark", required = false) String remark) {
        return cycleService.addCycleDietDetail(cycleId, foodId, weekDay, category, remark);
    }
    @RequestMapping("/diet-cycle-add")
    public CommonResult addDietCycle(
            @RequestParam("cycleName") String cycleName,
            @RequestParam("cycleType") String cycleType,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate) {
        return cycleService.addDietCycle(cycleName, cycleType, startDate, endDate);
    }
    @RequestMapping("/diet-cycle-delete")
    public CommonResult deleteDietCycle(@RequestParam("cycleId") Integer cycleId) {
        return cycleService.deleteDietCycle(cycleId);
    }
    @RequestMapping("/assign-cycle")
    public CommonResult assignCycle(@RequestParam("customerId") Integer customerId,
                                   @RequestParam("cycleId") Integer cycleId )
    {
        return cycleService.assignCycle(customerId,cycleId);
    }
    @RequestMapping("/manager-query-customers-with-cycle")
    public CommonResult queryCustomersWithCycle(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "customerName", required = false) String customerName) {
        return cycleService.queryCustomersWithCycle(page, size, customerName);
    }

    @RequestMapping("/caregiver-query-customers")
    public CommonResult CqueryCustomersWithCycle(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size,
            @RequestParam(value = "customerName", required = false) String customerName) {
        return cycleService.CqueryCustomersWithCycle(page, size, customerName);
    }
    @RequestMapping("/update-remark")
    public CommonResult updateDietRemark(
            @RequestParam("customerId") Integer customerId,
            @RequestParam("remark") String remark) {
        return cycleService.updateDietRemark(customerId, remark);
    }
    @RequestMapping("/today-diet")
    public CommonResult getTodayDiet(){
        return cycleService.getTodayDiet();
    }

    @RequestMapping("/dishes")
    CommonResult queryDish(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                @RequestParam(value = "size", defaultValue = "10") Integer size,
                                @RequestParam(value = "foodName",required = false) String name)
    {
        return  cycleService.dishes(page,size,name);
    }
    @RequestMapping("/adddish")
    CommonResult addDish(@RequestParam(value = "foodName") String name)
    {
        return  cycleService.addDishes(name);
    }
    @RequestMapping("/updatedish")
    CommonResult addDish(@RequestParam(value = "foodName") String name,
                         @RequestParam(value = "id") Integer Id)
    {
        return  cycleService.updateDishes(name,Id);
    }
    @RequestMapping("/deletefood")
    CommonResult deleteDish(
                         @RequestParam(value = "id") Integer Id)
    {
        return  cycleService.deletedish(Id);
    }
}
