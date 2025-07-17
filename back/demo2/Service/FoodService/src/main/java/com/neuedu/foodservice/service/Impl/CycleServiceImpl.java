package com.neuedu.foodservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.foodservice.Feign.CustomerFeign;
import com.neuedu.foodservice.interceptor.JWTInterceptor;
import com.neuedu.foodservice.interceptor.JWTUtil;
import com.neuedu.foodservice.mapper.CustomerDietConfigurationMapper;
import com.neuedu.foodservice.mapper.CycleDietDetailMapper;
import com.neuedu.foodservice.mapper.CycleMapper;
import com.neuedu.foodservice.mapper.FoodMapper;
import com.neuedu.foodservice.service.CycleService;
import com.neuedu.po.customer.Customer;
import com.neuedu.po.customer.GoOutApply;
import com.neuedu.po.food.CustomerDietConfiguration;
import com.neuedu.po.food.CycleDietDetail;
import com.neuedu.po.food.Food;
import com.neuedu.po.food.dietCycle;
import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import org.apache.ibatis.jdbc.Null;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CycleServiceImpl implements CycleService {
    @Autowired
    CycleMapper cycleMapper;
    @Autowired
    CycleDietDetailMapper cycleDietDetailMapper;
    @Autowired
    FoodMapper foodMapper;
    @Autowired
    CustomerDietConfigurationMapper customerDietConfigurationMapper;
    @Override
    public CommonResult listCycles() {
       return new CommonResult<>(cycleMapper.selectList(null)) ;
    }

    @Override
    public CommonResult CycleDetail(Integer cycleId) {
        // 1. 查询所有该周期ID的饮食细节
        QueryWrapper<CycleDietDetail> wrapper = new QueryWrapper<>();
        wrapper.eq("cycle_id", cycleId);
        List<CycleDietDetail> details = cycleDietDetailMapper.selectList(wrapper);

        // 2. 查询所有涉及到的food_id
        List<Integer> foodIds = details.stream().map(CycleDietDetail::getFoodId).distinct().collect(Collectors.toList());
        Map<Integer, String> foodNameMap = new HashMap<>();
        if (!foodIds.isEmpty()) {
            List<Food> foods = foodMapper.selectBatchIds(foodIds);
            foodNameMap = foods.stream().collect(Collectors.toMap(Food::getId, Food::getFoodName));
        }

        // 3. 分类组装（包含ID信息）
        Map<String, Map<String, List<Map<String, Object>>>> result = new HashMap<>();
        for (CycleDietDetail detail : details) {
            String weekDay = detail.getWeekDay();
            String category = detail.getCategory();
            String foodName = foodNameMap.getOrDefault(detail.getFoodId(), "未知食物");

            // 创建包含ID和食物信息的Map
            Map<String, Object> foodInfo = new HashMap<>();
            foodInfo.put("id", detail.getId());           // 细节表ID
            foodInfo.put("foodId", detail.getFoodId());   // 食物ID
            foodInfo.put("foodName", foodName);           // 食物名称
            foodInfo.put("status", detail.getStatus());   // 状态
            foodInfo.put("remark", detail.getRemark());   // 备注

            result
                    .computeIfAbsent(weekDay, k -> new HashMap<>())
                    .computeIfAbsent(category, k -> new ArrayList<>())
                    .add(foodInfo);
        }

        return CommonResult.success(result);
    }

    @Override
    public CommonResult getFoodsByCycleAndDayAndCategory(Integer cycleId, String weekDay, String category) {
        try {
            // 1. 根据周期ID、周几、餐次查询对应的饮食细节
            QueryWrapper<CycleDietDetail> wrapper = new QueryWrapper<>();
            wrapper.eq("cycle_id", cycleId);
            wrapper.eq("week_day", weekDay);
            wrapper.eq("category", category);
            List<CycleDietDetail> details = cycleDietDetailMapper.selectList(wrapper);

            if (details.isEmpty()) {
                return CommonResult.success(new ArrayList<>());
            }

            // 2. 获取所有food_id
            List<Integer> foodIds = details.stream()
                    .map(CycleDietDetail::getFoodId)
                    .distinct()
                    .collect(Collectors.toList());

            // 3. 查询食物信息
            List<Food> foods = foodMapper.selectBatchIds(foodIds);
            Map<Integer, Food> foodMap = foods.stream()
                    .collect(Collectors.toMap(Food::getId, food -> food));

            // 4. 组装结果：包含细节表ID和完整的食物信息
            List<Map<String, Object>> result = new ArrayList<>();
            for (CycleDietDetail detail : details) {
                Map<String, Object> item = new HashMap<>();
                item.put("detailId", detail.getId());        // 细节表ID
                item.put("foodId", detail.getFoodId());      // 食物ID
                item.put("status", detail.getStatus());      // 状态
                item.put("remark", detail.getRemark());      // 备注

                // 添加食物信息
                Food food = foodMap.get(detail.getFoodId());
                if (food != null) {
                    item.put("foodName", food.getFoodName());
                    item.put("ingredients", food.getIngredients());
                    item.put("foodStatus", food.getStatus());
                    item.put("adjustmentRemark", food.getAdjustmentRemark());
                    item.put("careNeedRemark", food.getCareNeedRemark());
                }

                result.add(item);
            }

            return CommonResult.success(result);

        } catch (Exception e) {
            return CommonResult.failed("查询失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult deleteCycleDietDetail(Integer detailId) {
        try {
            // 1. 先查询该记录是否存在
            CycleDietDetail detail = cycleDietDetailMapper.selectById(detailId);
            if (detail == null) {
                return CommonResult.failed("要删除的记录不存在");
            }

            // 2. 执行删除操作
            int result = cycleDietDetailMapper.deleteById(detailId);

            if (result > 0) {
                return CommonResult.success("删除成功");
            } else {
                return CommonResult.failed("删除失败");
            }

        } catch (Exception e) {
            return CommonResult.failed("删除失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult getAvailableFoods(Integer cycleId, String weekDay, String category) {
        // 1. 查出已选菜品
        QueryWrapper<CycleDietDetail> wrapper = new QueryWrapper<>();
        wrapper.eq("cycle_id", cycleId);
        wrapper.eq("week_day", weekDay);
        wrapper.eq("category", category);
        List<CycleDietDetail> details = cycleDietDetailMapper.selectList(wrapper);

        List<Integer> selectedFoodIds = details.stream()
                .map(CycleDietDetail::getFoodId)
                .distinct()
                .collect(Collectors.toList());

        // 2. 查出所有菜品
        List<Food> allFoods = foodMapper.selectList(null);

        // 3. 过滤出未被选中的菜品
        List<Food> availableFoods;
        if (selectedFoodIds.isEmpty()) {
            availableFoods = allFoods;
        } else {
            availableFoods = allFoods.stream()
                    .filter(food -> !selectedFoodIds.contains(food.getId()))
                    .collect(Collectors.toList());
        }

        return CommonResult.success(availableFoods);
    }

    @Override
    public CommonResult addCycleDietDetail(Integer cycleId, Integer foodId, String weekDay, String category, String remark) {
        try {
            // 检查是否已存在相同记录，避免重复添加
            QueryWrapper<CycleDietDetail> wrapper = new QueryWrapper<>();
            wrapper.eq("cycle_id", cycleId)
                    .eq("food_id", foodId)
                    .eq("week_day", weekDay)
                    .eq("category", category);
            if (cycleDietDetailMapper.selectCount(wrapper) > 0) {
                return CommonResult.failed("该菜品已存在于该周期、餐次、周几下");
            }

            CycleDietDetail detail = new CycleDietDetail();
            detail.setId(null);
            detail.setCycleId(cycleId);
            detail.setFoodId(foodId);
            detail.setWeekDay(weekDay);
            detail.setCategory(category);
            detail.setRemark(remark);
            detail.setStatus("1"); // 默认状态

            int result = cycleDietDetailMapper.insert(detail);
            if (result > 0) {
                return CommonResult.success("添加成功");
            } else {
                return CommonResult.failed("添加失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("添加失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult addDietCycle(String cycleName, String cycleType, String startDate, String endDate) {
        try {
            dietCycle cycle = new dietCycle();
            cycle.setId(null);
            cycle.setCycleName(cycleName);
            cycle.setCycleType(cycleType);
            cycle.setStartDate(LocalDateTime.parse(startDate));
            cycle.setEndDate(LocalDateTime.parse(endDate));
            cycle.setStatus("启用");
            cycle.setCreateTime(LocalDateTime.now());
            cycle.setUpdateTime(LocalDateTime.now());

            int result = cycleMapper.insert(cycle);
            if (result > 0) {
                return CommonResult.success("新增膳食周期成功");
            } else {
                return CommonResult.failed("新增失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("新增失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult deleteDietCycle(Integer cycleId) {
        try {
            // 1. 删除周期细节表中所有该周期ID的内容
            QueryWrapper<CycleDietDetail> detailWrapper = new QueryWrapper<>();
            detailWrapper.eq("cycle_id", cycleId);
            cycleDietDetailMapper.delete(detailWrapper);

            // 2. 删除周期表中的该周期
            int result = cycleMapper.deleteById(cycleId);

            if (result > 0) {
                return CommonResult.success("删除成功");
            } else {
                return CommonResult.failed("周期不存在或删除失败");
            }
        } catch (Exception e) {
            return CommonResult.failed("删除失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult assignCycle(Integer customerId, Integer cycleId) {
        // 1. 查询该客户是否已配置过
        QueryWrapper<CustomerDietConfiguration> wrapper = new QueryWrapper<>();
        wrapper.eq("customer_id", customerId);
        CustomerDietConfiguration existing = customerDietConfigurationMapper.selectOne(wrapper);

        int result;
        if (existing != null) {
            // 已存在，更新
            existing.setCycleId(cycleId);
            result = customerDietConfigurationMapper.updateById(existing);
        } else {
            // 不存在，插入
            CustomerDietConfiguration customerDietConfiguration = new CustomerDietConfiguration();
            customerDietConfiguration.setCustomerId(customerId);
            customerDietConfiguration.setCycleId(cycleId);
            result = customerDietConfigurationMapper.insert(customerDietConfiguration);
        }

        if (result <= 0) return new CommonResult<>().failed("失败了");
        return new CommonResult(result);
    }
@Autowired
    CustomerFeign customerFeign;
    @Override
    public CommonResult queryCustomersWithCycle(Integer page, Integer size, String customerName) {
        // 1. Feign请求客户分页数据
        CommonResult customerResult = customerFeign.queryCustomers(page, size,customerName,((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest().getHeader("token"),1);
        if (customerResult == null || customerResult.getResult() == null) {
            return CommonResult.failed("客户数据获取失败");
        }
        Map<String, Object> data = (Map<String, Object>) customerResult.getResult();
        List<Map<String, Object>> customers = (List<Map<String, Object>>) data.get("records");
        if (customers == null) customers = new ArrayList<>();
        // 2. 批量查客户ID对应的周期ID
        List<Integer> customerIds = customers.stream()
                .map(c -> (Integer) c.get("id"))
                .collect(Collectors.toList());
        if (customerIds.isEmpty()) {
            return CommonResult.success(customers);
        }
        // 查询所有客户的膳食配置
        QueryWrapper<CustomerDietConfiguration> configWrapper = new QueryWrapper<>();
        configWrapper.in("customer_id", customerIds);
        List<CustomerDietConfiguration> configs = customerDietConfigurationMapper.selectList(configWrapper);
        Map<Integer, CustomerDietConfiguration> customerIdToConfig = configs.stream()
                .collect(Collectors.toMap(CustomerDietConfiguration::getCustomerId, c -> c));

        // 批量查周期名
        List<Integer> cycleIds = configs.stream()
                .map(CustomerDietConfiguration::getCycleId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> cycleIdToName = new HashMap<>();
        Map<Integer, String> cycleIdToType = new HashMap<>();
        if (!cycleIds.isEmpty()) {
            List<dietCycle> cycles = cycleMapper.selectBatchIds(cycleIds);
            cycleIdToName = cycles.stream().collect(Collectors.toMap(dietCycle::getId, dietCycle::getCycleName));
            cycleIdToType = cycles.stream().collect(Collectors.toMap(dietCycle::getId, dietCycle::getCycleType));
        }

        // 3. 组装返回
        for (Map<String, Object> customer : customers) {
            Integer cid = (Integer) customer.get("id");
            CustomerDietConfiguration config = customerIdToConfig.get(cid);
            Integer cycleId = config != null ? config.getCycleId() : null;
            customer.put("cycleId", cycleId);
            customer.put("cycleName", cycleId != null ? cycleIdToName.getOrDefault(cycleId, "") : null);
            customer.put("cycleType", cycleId != null ? cycleIdToType.getOrDefault(cycleId, "") : null);
            customer.put("remark", config != null ? config.getRemark() : null); // 新增remark
        }

        return CommonResult.success(customers);
    }

    @Override
    public CommonResult CqueryCustomersWithCycle(Integer page, Integer size, String customerName) {
        // 1. Feign请求客户分页数据
        CommonResult customerResult = customerFeign.listCareGiverCustomers(
                page, size, customerName, 1,
                ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                        .getRequest().getHeader("token")
        );
        if (customerResult == null || customerResult.getResult() == null) {
            return CommonResult.failed("客户数据获取失败");
        }
        Map<String, Object> data = (Map<String, Object>) customerResult.getResult();
        List<Map<String, Object>> customers = (List<Map<String, Object>>) data.get("list");
        if (customers == null) customers = new ArrayList<>();

        // 2. 批量查客户ID对应的周期ID
        List<Integer> customerIds = customers.stream()
                .map(dto -> {
                    Map<String, Object> customer = (Map<String, Object>) dto.get("customer");
                    if (customer == null) return null;
                    Object idObj = customer.get("id");
                    if (idObj instanceof Integer) return (Integer) idObj;
                    if (idObj instanceof Number) return ((Number) idObj).intValue();
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (customerIds.isEmpty()) {
            data.put("list", customers);
            return CommonResult.success(data);
        }

        // 查询所有客户的膳食配置
        QueryWrapper<CustomerDietConfiguration> configWrapper = new QueryWrapper<>();
        configWrapper.in("customer_id", customerIds);
        List<CustomerDietConfiguration> configs = customerDietConfigurationMapper.selectList(configWrapper);
        Map<Integer, CustomerDietConfiguration> customerIdToConfig = configs.stream()
                .collect(Collectors.toMap(CustomerDietConfiguration::getCustomerId, c -> c));

        // 批量查周期名
        List<Integer> cycleIds = configs.stream()
                .map(CustomerDietConfiguration::getCycleId)
                .distinct()
                .collect(Collectors.toList());
        Map<Integer, String> cycleIdToName = new HashMap<>();
        Map<Integer, String> cycleIdToType = new HashMap<>();
        if (!cycleIds.isEmpty()) {
            List<dietCycle> cycles = cycleMapper.selectBatchIds(cycleIds);
            cycleIdToName = cycles.stream().collect(Collectors.toMap(dietCycle::getId, dietCycle::getCycleName));
            cycleIdToType = cycles.stream().collect(Collectors.toMap(dietCycle::getId, dietCycle::getCycleType));
        }

        // 3. 组装返回
        for (Map<String, Object> customerDto : customers) {
            Map<String, Object> customer = (Map<String, Object>) customerDto.get("customer");
            if (customer == null) continue;
            Object idObj = customer.get("id");
            Integer cid = null;
            if (idObj instanceof Integer) {
                cid = (Integer) idObj;
            } else if (idObj instanceof Number) {
                cid = ((Number) idObj).intValue();
            }
            if (cid == null) continue;

            CustomerDietConfiguration config = customerIdToConfig.get(cid);
            Integer cycleId = config != null ? config.getCycleId() : null;
            String cycleName = cycleId != null ? cycleIdToName.getOrDefault(cycleId, "") : null;
            String cycleType= cycleId != null ? cycleIdToType.getOrDefault(cycleId, "") : null;
            String remark = config != null ? config.getRemark() : null;

            // 放到 customerDto 顶层
            customerDto.put("cycleId", cycleId);
            customerDto.put("cycleName", cycleName);
            customerDto.put("remark", remark);

            // 也同步放到 customer 里（可选，便于前端直接用）
            customer.put("cycleId", cycleId);
            customer.put("cycleName", cycleName);
            customer.put("remark", remark);
            customer.put("cycleType",cycleType);
        }

        data.put("list", customers);
        return CommonResult.success(data);
    }
    @Override
    public CommonResult updateDietRemark(Integer customerId, String remark) {
        // 1. 查询该客户的膳食配置
        QueryWrapper<CustomerDietConfiguration> wrapper = new QueryWrapper<>();
        wrapper.eq("customer_id", customerId);
        CustomerDietConfiguration config = customerDietConfigurationMapper.selectOne(wrapper);

        if (config == null) {
            return CommonResult.failed("该客户没有膳食周期配置，无法添加备注");
        }

        // 2. 更新备注
        config.setRemark(remark);
        int result = customerDietConfigurationMapper.updateById(config);

        if (result > 0) {
            return CommonResult.success("备注更新成功");
        } else {
            return CommonResult.failed("备注更新失败");
        }
    }

    @Override
    public CommonResult getTodayDiet() {
        try {
            // 1. 获取今天的日期
            LocalDate today = LocalDate.now();

            // 2. 获取今天是周几（中文）
            String todayWeekDay = getChineseWeekDay(today.getDayOfWeek());

            // 3. 查询所有周期，筛选出今天在有效期内的周期
            List<dietCycle> allCycles = cycleMapper.selectList(null);
            List<dietCycle> validCycles = allCycles.stream()
                    .filter(cycle -> {
                        LocalDate startDate = cycle.getStartDate().toLocalDate();
                        LocalDate endDate = cycle.getEndDate().toLocalDate();
                        return !today.isBefore(startDate) && !today.isAfter(endDate);
                    })
                    .collect(Collectors.toList());

            if (validCycles.isEmpty()) {
                return CommonResult.failed("今天没有有效的饮食周期");
            }

            // 4. 选择ID最小的周期
            dietCycle selectedCycle = validCycles.stream()
                    .min((c1, c2) -> Integer.compare(c1.getId(), c2.getId()))
                    .orElse(null);

            if (selectedCycle == null) {
                return CommonResult.failed("无法选择有效的饮食周期");
            }

            // 5. 查询当天的三餐安排
            QueryWrapper<CycleDietDetail> wrapper = new QueryWrapper<>();
            wrapper.eq("cycle_id", selectedCycle.getId());
            wrapper.eq("week_day", todayWeekDay);
            wrapper.in("category", Arrays.asList("早餐", "午餐", "晚餐"));
            List<CycleDietDetail> details = cycleDietDetailMapper.selectList(wrapper);

            // 6. 获取所有food_id
            List<Integer> foodIds = details.stream()
                    .map(CycleDietDetail::getFoodId)
                    .distinct()
                    .collect(Collectors.toList());

            // 7. 查询食物信息
            Map<Integer, String> foodNameMap = new HashMap<>();
            if (!foodIds.isEmpty()) {
                List<Food> foods = foodMapper.selectBatchIds(foodIds);
                foodNameMap = foods.stream()
                        .collect(Collectors.toMap(Food::getId, Food::getFoodName));
            }

            // 8. 按餐次分类组装结果
            Map<String, List<Map<String, Object>>> result = new HashMap<>();
            result.put("breakfast", new ArrayList<>()); // 早餐
            result.put("lunch", new ArrayList<>());     // 午餐
            result.put("dinner", new ArrayList<>());    // 晚餐

            for (CycleDietDetail detail : details) {
                Map<String, Object> foodInfo = new HashMap<>();
                foodInfo.put("id", detail.getId());
                foodInfo.put("foodId", detail.getFoodId());
                foodInfo.put("foodName", foodNameMap.getOrDefault(detail.getFoodId(), "未知食物"));
                foodInfo.put("status", detail.getStatus());
                foodInfo.put("remark", detail.getRemark());

                switch (detail.getCategory()) {
                    case "早餐":
                        result.get("breakfast").add(foodInfo);
                        break;
                    case "午餐":
                        result.get("lunch").add(foodInfo);
                        break;
                    case "晚餐":
                        result.get("dinner").add(foodInfo);
                        break;
                }
            }

            // 9. 添加周期信息
            Map<String, Object> finalResult = new HashMap<>();
            finalResult.put("cycleId", selectedCycle.getId());
            finalResult.put("cycleName", selectedCycle.getCycleName());
            finalResult.put("today", today.toString());
            finalResult.put("weekDay", todayWeekDay);
            finalResult.put("meals", result);

            return CommonResult.success(finalResult);

        } catch (Exception e) {
            return CommonResult.failed("获取当天饮食安排失败: " + e.getMessage());
        }
    }

    @Override
    public CommonResult dishes(Integer page, Integer size, String name) {
        QueryWrapper<Food> wrapper = new QueryWrapper<>();
        if(StringUtils.hasText(name)){
            wrapper.like("food_name",name);
        }
        Page<Food> pageParam = new Page<>(page, size);
        Page<Food> resultPage = foodMapper.selectPage(pageParam,wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("list", resultPage.getRecords());        // 当前页数据
        result.put("total", resultPage.getTotal());         // 总记录数
        result.put("pages", resultPage.getPages());         // 总页数
        result.put("current", resultPage.getCurrent());     // 当前页
        result.put("size", resultPage.getSize());           // 每页大小

        return CommonResult.success(result);
    }

    @Override
    public CommonResult addDishes(String name) {
        if (name == null) {
            return CommonResult.failed("菜品名不能为空");
        }
        // 检查菜品是否已存在
        QueryWrapper<Food> wrapper = new QueryWrapper<>();
        wrapper.eq("food_name", name);
        if (foodMapper.selectCount(wrapper) > 0) {
            return CommonResult.failed("菜品已经存在");
        }
        Food food=new Food();
        food.setId(null);// 确保ID为null，让数据库自动生成
        food.setFoodName(name);
        food.setStatus("启用");
        int i=foodMapper.insert(food);
        CommonResult result = new CommonResult(food);
        if(i<=0){
            result.setNotInserted();
        }
        return result;
    }

    @Override
    public CommonResult updateDishes(String name, Integer id) {

        if (name!= null) {
            // 查询是否有其他用户使用了该用户名
            QueryWrapper<Food> wrapper = new QueryWrapper<>();
            wrapper.eq("food_name",name)
                    .ne("id",id); // 排除当前菜品

            Long count = foodMapper.selectCount(wrapper);
            if (count > 0) {
                // 用户名已被其他菜品使用
                return CommonResult.failed("该菜品名已经存在");

            }
        }

        // 用户名不存在冲突，执行更新操作
        Food food=new Food();
        food.setId(id);
        food.setFoodName(name);
        int i = foodMapper.updateById(food);
        CommonResult result = new CommonResult(i);
        if (i <= 0) {
            result.setNotUpdate();
        }
        return result;
    }

    @Override
    public CommonResult deletedish(Integer id) {
        System.out.println("我呀删除了");
        int i=foodMapper.deleteById(id);
        CommonResult result = new CommonResult(i);
        if (i <= 0) {
            result.failed("删除失败");
        }
        return result;
    }

    /**
     * 将DayOfWeek转换为中文周几
     */
    private String getChineseWeekDay(DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY: return "周一";
            case TUESDAY: return "周二";
            case WEDNESDAY: return "周三";
            case THURSDAY: return "周四";
            case FRIDAY: return "周五";
            case SATURDAY: return "周六";
            case SUNDAY: return "周日";
            default: return "未知";
        }
    }
}
