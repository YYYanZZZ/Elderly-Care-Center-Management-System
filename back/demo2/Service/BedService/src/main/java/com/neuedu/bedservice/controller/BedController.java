package com.neuedu.bedservice.controller;


import com.neuedu.bedservice.service.BedService;
import com.neuedu.po.Dto.AssignBedDto;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.building.Bed;
import com.neuedu.po.utils.CommonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class BedController {
    @Autowired
    private BedService bedService;
    //查询床位列表(无法查指定楼)
    @RequestMapping("/beds")
    public CommonResult BedList(      @RequestParam(value = "page", defaultValue = "1") Integer page,
                                      @RequestParam(value = "size", defaultValue = "10") Integer size,
                                      @RequestParam(value = "status",required = false) String status,
                                      @RequestParam(value = "roomid",required = false) Integer roomid,
                                      @RequestParam(value = "bedid",required = false) Integer bedid)
    {
        return bedService.getbeds(page,size,status,roomid,bedid);
    }
    //添加新床位 如果房间的床位数达到上限则创建失败
    @RequestMapping("/addbeds")
    public CommonResult addbed(@RequestBody Bed bed){
        return bedService.addbed(bed);
    }
    //更新床位信息 价格 状态
    @RequestMapping("/update")
    public CommonResult updatebed(@RequestBody UpdateBedDto request){
        return bedService.updatebed(request);
    }
    //给床安排客户 需要与客户服务联动
    @RequestMapping("/assign")
    public CommonResult Assignbed(@RequestBody AssignBedDto request){
        return bedService.Assignbed(request);
    }
    //微服务请求方法
    @RequestMapping("/getbed")
    public CommonResult GetBed(@RequestParam(value = "bedId") Integer bedId)
    {
        return bedService.GetBed(bedId);
    }
    @RequestMapping("/setbed")
    public CommonResult setBedCustomer(@RequestParam ("bedId") Integer bedId){
        System.out.println("我进来了");
        return bedService.setStatus(bedId);
    }
    @RequestMapping("/setbed2")
    CommonResult setBedCustomer2(@RequestParam ("bedId") Integer bedId){
        System.out.println("我进来了");
        return bedService.setStatus2(bedId);
    }
    @RequestMapping("/setbed3") //外出
    CommonResult setBedCustomer3(@RequestParam ("bedId") Integer bedId){
        System.out.println("我进来了");
        return bedService.setStatus3(bedId);
    }
    @RequestMapping("/setbed4") //外出
    CommonResult setBedCustomer4(@RequestParam ("bedId") Integer bedId){
        System.out.println("我进来了");
        return bedService.setStatus4(bedId);
    }
    @RequestMapping("/bednums") //床位综述
    CommonResult BedNums()
    {
        return bedService.getBedNums();
    }
    @RequestMapping("/bedavailablenums") //空闲床位综述
    CommonResult BedAvaiNums()
    {
        return bedService.getAvaiBedNums();
    }
    @RequestMapping("/bedoutnums") //外出床位综述
    CommonResult BedOutNums()
    {
        return bedService.getOutBedNums();
    }
    @RequestMapping("/bedmendnums")//修理床位综述
    CommonResult BedMendNums()
    {
        return bedService.getMendBedNums();
    }
    @RequestMapping("/bedpepnums")//有人床位综述
    CommonResult BedPepNums()
    {
        return bedService.getPepBedNums();
    }
    @RequestMapping("/bedchange")//给客户换床位 换的同时要把原有床位状态为0 原有房间 可用房加1 现有床位状态为用户当前的床位状态 现有床位的房间可用数量减1 还要把用户绑定的床换了
    CommonResult BedChange(@RequestParam(value = "bedId")//原有床位ID//
                                Integer bedId,
                           @RequestParam(value = "newBedId") //新床位ID
                                Integer newBedId,
                           @RequestParam(value = "customerId")
                                Integer customerId
                           )
    {
        return bedService.Changebed(bedId,newBedId,customerId);
    }
    @RequestMapping("/bedchange-later")//给客户换床位 换的同时要把原有床位状态为0 原有房间 可用房加1 现有床位状态为用户当前的床位状态 现有床位的房间可用数量减1 还要把用户绑定的床换了
    CommonResult BedChangeLater(@RequestParam(value = "bedId")//原有床位ID//
                           Integer bedId,
                           @RequestParam(value = "newBedId") //新床位ID
                           Integer newBedId,
                           @RequestParam(value = "customerId")
                           Integer customerId
    ){
        return bedService.BedChangeLater(bedId,newBedId,customerId);
    }

}
