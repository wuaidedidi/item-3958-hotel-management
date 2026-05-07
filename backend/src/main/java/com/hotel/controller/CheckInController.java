package com.hotel.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hotel.common.Result;
import com.hotel.dto.CheckInDTO;
import com.hotel.dto.ConsumptionDTO;
import com.hotel.dto.RenewalDTO;
import com.hotel.entity.CheckInRecord;
import com.hotel.service.CheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {

    @Autowired
    private CheckInService checkInService;

    @PostMapping
    public Result<CheckInRecord> checkIn(@Valid @RequestBody CheckInDTO dto) {
        CheckInRecord record = checkInService.checkIn(dto);
        return Result.success("入住成功", record);
    }

    @GetMapping("/page")
    public Result<IPage<CheckInRecord>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) String guestName,
            @RequestParam(required = false) Long roomTypeId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(checkInService.page(pageNum, pageSize, status, roomNumber, guestName, roomTypeId, startDate, endDate));
    }

    @GetMapping("/current")
    public Result<List<CheckInRecord>> listCheckedIn() {
        return Result.success(checkInService.listCheckedIn());
    }

    @GetMapping("/{id}")
    public Result<CheckInRecord> getById(@PathVariable Long id) {
        return Result.success(checkInService.getById(id));
    }

    @PostMapping("/renew")
    public Result<Map<String, Object>> renew(@Valid @RequestBody RenewalDTO dto) {
        Map<String, Object> result = checkInService.renew(dto);
        return Result.success("续房成功", result);
    }

    @GetMapping("/renew/calculate")
    public Result<Map<String, Object>> calculateRenewal(
            @RequestParam Long checkInId,
            @RequestParam int extraDays) {
        return Result.success(checkInService.calculateRenewal(checkInId, extraDays));
    }

    @PostMapping("/consume")
    public Result<?> consume(@Valid @RequestBody ConsumptionDTO dto) {
        checkInService.consume(dto);
        return Result.success("消费记录添加成功");
    }

    @PostMapping("/checkout/{id}")
    public Result<Map<String, Object>> checkOut(@PathVariable Long id) {
        Map<String, Object> result = checkInService.checkOut(id);
        return Result.success("结账成功", result);
    }

    @GetMapping("/checkout/preview/{id}")
    public Result<Map<String, Object>> checkOutPreview(@PathVariable Long id) {
        return Result.success(checkInService.getCheckOutPreview(id));
    }
}
