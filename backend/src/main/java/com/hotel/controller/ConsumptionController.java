package com.hotel.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.Result;
import com.hotel.entity.ConsumptionRecord;
import com.hotel.mapper.ConsumptionRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consumption")
public class ConsumptionController {

    @Autowired
    private ConsumptionRecordMapper consumptionRecordMapper;

    @GetMapping("/page")
    public Result<IPage<ConsumptionRecord>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long checkInId,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) String category) {
        return Result.success(consumptionRecordMapper.selectPageWithGuest(
                new Page<>(pageNum, pageSize), checkInId, roomNumber, category));
    }
}
