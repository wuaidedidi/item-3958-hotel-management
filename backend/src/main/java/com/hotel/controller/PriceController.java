package com.hotel.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hotel.common.Result;
import com.hotel.dto.PriceAdjustDTO;
import com.hotel.entity.PriceAdjustment;
import com.hotel.service.PriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/price")
public class PriceController {

    @Autowired
    private PriceService priceService;

    @PostMapping("/adjust")
    public Result<?> adjustPrice(@Valid @RequestBody PriceAdjustDTO dto,
                                  @RequestParam(defaultValue = "admin") String operator) {
        priceService.adjustPrice(dto, operator);
        return Result.success("调价成功");
    }

    @GetMapping("/history")
    public Result<IPage<PriceAdjustment>> history(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long roomTypeId) {
        return Result.success(priceService.page(pageNum, pageSize, roomTypeId));
    }
}
