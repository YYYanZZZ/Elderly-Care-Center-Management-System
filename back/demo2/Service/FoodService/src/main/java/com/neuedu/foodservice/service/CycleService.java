package com.neuedu.foodservice.service;

import com.neuedu.po.utils.CommonResult;

public interface CycleService {
    CommonResult listCycles();

    CommonResult CycleDetail(Integer cycleId);

    CommonResult getFoodsByCycleAndDayAndCategory(Integer cycleId, String weekDay, String category);
    CommonResult deleteCycleDietDetail(Integer detailId);

    CommonResult getAvailableFoods(Integer cycleId, String weekDay, String category);

    CommonResult addCycleDietDetail(Integer cycleId, Integer foodId, String weekDay, String category, String remark);

    CommonResult addDietCycle(String cycleName, String cycleType, String startDate, String endDate);

    CommonResult deleteDietCycle(Integer cycleId);

    CommonResult assignCycle(Integer customerId, Integer cycleId);

    CommonResult queryCustomersWithCycle(Integer page, Integer size, String customerName);

    CommonResult CqueryCustomersWithCycle(Integer page, Integer size, String customerName);
    CommonResult updateDietRemark(Integer customerId, String remark);

    CommonResult getTodayDiet();

    CommonResult dishes(Integer page, Integer size, String name);

    CommonResult addDishes(String name);

    CommonResult updateDishes(String name, Integer id);

    CommonResult deletedish(Integer id);
}
