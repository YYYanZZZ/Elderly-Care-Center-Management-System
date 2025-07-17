package com.neuedu.bedservice.service.Impl;

import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neuedu.bedservice.feign.CustomerFeign;
import com.neuedu.bedservice.mapper.BedMapper;
import com.neuedu.bedservice.mapper.BuildingMapper;
import com.neuedu.bedservice.mapper.FloorMapper;
import com.neuedu.bedservice.mapper.RoomMapper;
import com.neuedu.bedservice.service.BedService;
import com.neuedu.po.Dto.AssignBedDto;
import com.neuedu.po.Dto.BedDto;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.building.*;
import com.neuedu.po.user.User;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
public class BedServiceImpl implements BedService {
    @Autowired
    private BedMapper bedMapper;
    @Autowired
    private RoomMapper roomMapper;
    @Autowired
    private BuildingMapper buildingMapper;
    @Autowired
    private FloorMapper floorMapper;
    @Autowired
    CustomerFeign customerFeign;


    @Override
    public CommonResult getbeds(Integer page, Integer size, String status,
                               Integer roomid, Integer bedid) {
        // 1. 构建查询条件
        QueryWrapper<Bed> wrapper = new QueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq("status", status);
        }
        if (roomid != null) {
            wrapper.eq("room_id", roomid);
        }
        if (bedid != null) {
            wrapper.eq("id", bedid);
        }

        // 2. 分页查询
        Page<Bed> pageParam = new Page<>(page, size);
        Page<Bed> resultPage = bedMapper.selectPage(pageParam, wrapper);

        // 3. 获取每个床位的详细信息
        List<BedVO> bedVOList = new ArrayList<>();
        for (Bed bed : resultPage.getRecords()) {
            BedVO bedVO = bedMapper.selectBedWithDetails(bed.getId());
            if (bedVO != null) {
                bedVOList.add(bedVO);
            }
        }

        // 4. 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("list", bedVOList);        // 当前页数据
        result.put("total", resultPage.getTotal());         // 总记录数
        result.put("pages", resultPage.getPages());         // 总页数
        result.put("current", resultPage.getCurrent());     // 当前页
        result.put("size", resultPage.getSize());           // 每页大小

        return CommonResult.success(result);
    }

    @Override
    public CommonResult addbed(Bed bed) {
        QueryWrapper<Bed> wrapper = new QueryWrapper<>();
        Room room=roomMapper.selectById(bed.getRoomId());
        if (room.getAvailableBeds()<0) {
            return CommonResult.failed("该房间已满无法创建新床位");
        }
        bed.setId(null);// 确保ID为null，让数据库自动生成
        bed.setStatus(0);
        bed.setCreateTime(LocalDateTime.now());
        bed.setUpdateTime(LocalDateTime.now());
        int i=bedMapper.insert(bed);
        CommonResult result = new CommonResult(bed);
        if(i<=0){
            result.setNotInserted();
        }
        return result;
    }

    @Override
    public CommonResult updatebed(UpdateBedDto request) {
        Bed bed=bedMapper.selectById(request.getId());
        if(request.getPrice()!=null)
            bed.setPrice(request.getPrice());
        if (request.getStatus()!=null)
            bed.setStatus(request.getStatus());
        bed.setUpdateTime(LocalDateTime.now());
        int i=bedMapper.updateById(bed);
        CommonResult result=new CommonResult(i);
        if(i<=0){
            result.setNotUpdate();
        }
        return result;
    }

    @Override
    public CommonResult Assignbed(AssignBedDto request) {
        Bed bed=bedMapper.selectById(request.getBedId());
        bed.setUpdateTime(LocalDateTime.now());

        if (!"空闲".equals(bed.getStatus())) {
            return CommonResult.failed("该床位已被占用");
        }
        bed.setStatus(1);
        bed.setUpdateTime(LocalDateTime.now());
        int i=bedMapper.updateById(bed);
        CommonResult result=new CommonResult(i);
        if(i<=0){
            result.setNotUpdate();
        }
        return result;
    }

    @Override
    public CommonResult GetBed(Integer bedId) {
        Bed bed=bedMapper.selectById(bedId);
        Room room=roomMapper.selectById(bed.getRoomId());
        Floor floor=floorMapper.selectById(room.getFloor());
        Building building=buildingMapper.selectById(floor.getBuildingId());
        BedDto bedDto=new BedDto();
        bedDto.setBedNumber(bed.getBedNumber());
        bedDto.setRoomName(room.getRoomNumber());
        bedDto.setBuildingName(building.getName());
        bedDto.setFloor(floor.getFloorName());
        CommonResult result=new CommonResult(bedDto);
        return result;
    }

//    @Override
//    @Transactional(isolation = Isolation.READ_COMMITTED, timeout = 60)
//    public CommonResult setStatus(Integer bedId) {
//        System.out.println("我进来到实现了");
//        System.out.println(bedId);
//        Bed bed=bedMapper.selectById(bedId);
//        bed.setStatus(1);
//        bed.setUpdateTime(LocalDateTime.now());
//        System.out.println(bed);
//        int i=bedMapper.updateById(bed);
//        System.out.println("i的值：" +i);
//        CommonResult result=new CommonResult(i);
//        System.out.println(result);
//        if(i<=0){
//            result.setNotUpdate();
//        }
//        return result;
//    }

    @Transactional
    public CommonResult setStatus(Integer bedId) {
            Bed bed = bedMapper.selectById(bedId);
            System.out.println(bed);
            bed.setStatus(1);
            bed.setUpdateTime(LocalDateTime.now());
            System.out.println(bed.getId());
            Room room=roomMapper.selectById(bed.getRoomId());
            room.setAvailableBeds(room.getAvailableBeds()-1);
           int i=roomMapper.updateById(room);
           CommonResult result=new CommonResult<>(i);
            if(i<=0)
               return result.failed("房间空余数更新失败");
            return new CommonResult(bedMapper.updateById(bed));

        }
    @Transactional
    public CommonResult setStatus4(Integer bedId) {
        Bed bed = bedMapper.selectById(bedId);
        System.out.println(bed);
        bed.setStatus(1);
        bed.setUpdateTime(LocalDateTime.now());
        System.out.println(bed.getId());
        return new CommonResult(bedMapper.updateById(bed));

    }

    @Override
    public CommonResult setStatus2(Integer bedId) {
        Bed bed = bedMapper.selectById(bedId);
        System.out.println(bed);
        bed.setStatus(0);
        bed.setUpdateTime(LocalDateTime.now());
        System.out.println(bed.getId());
        //
        Room room=roomMapper.selectById(bed.getRoomId());
        room.setAvailableBeds(room.getAvailableBeds()+1);
        int i=roomMapper.updateById(room);
        CommonResult result=new CommonResult<>(i);
        if(i<=0)
            return result.failed("房间空余数更新失败");
        return new CommonResult(bedMapper.updateById(bed));
    }
    @Override
    public CommonResult setStatus3(Integer bedId) {
        Bed bed = bedMapper.selectById(bedId);
        System.out.println(bed);
        bed.setStatus(2);
        bed.setUpdateTime(LocalDateTime.now());
        System.out.println(bed.getId());
        return new CommonResult(bedMapper.updateById(bed));
    }

    @Override
    public CommonResult getBedNums() {
        return new CommonResult(bedMapper.selectCount(null));
    }

    @Override
    public CommonResult getAvaiBedNums() {
        QueryWrapper<Bed> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 0);
        return  new CommonResult(bedMapper.selectCount(wrapper));
    }

    @Override
    public CommonResult getOutBedNums() {
        QueryWrapper<Bed> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 2);
        return  new CommonResult(bedMapper.selectCount(wrapper));
    }

    @Override
    public CommonResult getMendBedNums() {
        QueryWrapper<Bed> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 3);
        return  new CommonResult(bedMapper.selectCount(wrapper));
    }

    @Override
    public CommonResult getPepBedNums() {
        QueryWrapper<Bed> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        Long count1=bedMapper.selectCount(wrapper);
        QueryWrapper<Bed> wrapper2 = new QueryWrapper<>();
        wrapper2.eq("status", 2);
        Long count2=bedMapper.selectCount(wrapper2);
        Long count=count1+count2;
        return  new CommonResult(count);
    }

    @Transactional
    @Override
    public CommonResult Changebed(Integer bedId, Integer newBedId, Integer customerId) {
            // 1. 获取旧床和新床信息
            Bed oldBed = bedMapper.selectById(bedId);
            Bed newBed = bedMapper.selectById(newBedId);
            if (oldBed == null || newBed == null) {
                return CommonResult.failed("Bed not found");
            }
            // 3. 更新新床状态
            newBed.setStatus(oldBed.getStatus());
            bedMapper.updateById(newBed);

            // 2. 更新旧床状态 0 (available)
            oldBed.setStatus(0);
            bedMapper.updateById(oldBed);



            //4. 更新旧/新床对应的房间可用量
            Room oldRoom =roomMapper.selectById(oldBed.getRoomId());
            Room newRoom=roomMapper.selectById(newBed.getRoomId());
            if(newRoom.getId()==oldRoom.getId()){
                return new CommonResult<>();
            }
            oldRoom.setAvailableBeds(oldRoom.getAvailableBeds()+1);
            newRoom.setAvailableBeds(newRoom.getAvailableBeds()-1);
           int i= roomMapper.updateById(oldRoom);
            int j =roomMapper.updateById(newRoom);
            CommonResult result1=new CommonResult(i);
            CommonResult result2=new CommonResult(j);
            if(result2.getCode()!=200&&result1.getCode()!=200){
                return CommonResult.failed("床位房间状态更新失败");
            }
            return result1;
//            // 5. 调用客户服务更改客户的床
//            // TODO: Call customer service to update bed binding
//            String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
//                    .getRequest().getHeader("token");
//            CommonResult result=customerFeign.changeCustomerBed(customerId,newBedId,token);
//            if(result.getCode()==200){
//                return result;
//            }
//            return CommonResult.failed("更新失败了 回滚");


    }

    @Override
    public CommonResult BedChangeLater(Integer bedId, Integer newBedId, Integer customerId) {
        String token = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest().getHeader("token");
            CommonResult result=customerFeign.changeCustomerBed(customerId,newBedId,token);
            if(result.getCode()==200){
                return result;
            }
            return CommonResult.failed("更新失败了 回滚");
    }


}



