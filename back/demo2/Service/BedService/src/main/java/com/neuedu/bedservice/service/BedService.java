package com.neuedu.bedservice.service;
import com.neuedu.po.Dto.AssignBedDto;
import com.neuedu.po.Dto.UpdateBedDto;
import com.neuedu.po.building.Bed;
import com.neuedu.po.utils.CommonResult;

public interface BedService {
    CommonResult getbeds(Integer page, Integer size, String status, Integer roomid, Integer bedid);

    CommonResult addbed(Bed bed);

    CommonResult updatebed(UpdateBedDto request);

    CommonResult Assignbed(AssignBedDto request);

    CommonResult GetBed(Integer bedId);

    CommonResult setStatus(Integer bedId);

    CommonResult setStatus2(Integer bedId);

    CommonResult setStatus3(Integer bedId);

    CommonResult getBedNums();

    CommonResult getAvaiBedNums();

    CommonResult getOutBedNums();

    CommonResult getMendBedNums();

    CommonResult getPepBedNums();

    CommonResult Changebed(Integer bedId, Integer newBedId, Integer customerId);

    CommonResult BedChangeLater(Integer bedId, Integer newBedId, Integer customerId);

    CommonResult setStatus4(Integer bedId);
}
