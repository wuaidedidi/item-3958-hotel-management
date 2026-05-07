package com.hotel.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hotel.common.Result;
import com.hotel.entity.RoomType;
import com.hotel.service.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-type")
public class RoomTypeController {

    @Autowired
    private RoomTypeService roomTypeService;

    @GetMapping("/page")
    public Result<IPage<RoomType>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        return Result.success(roomTypeService.page(pageNum, pageSize, name));
    }

    @GetMapping("/list")
    public Result<List<RoomType>> listAll() {
        return Result.success(roomTypeService.listAll());
    }

    @GetMapping("/{id}")
    public Result<RoomType> getById(@PathVariable Long id) {
        return Result.success(roomTypeService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody RoomType roomType) {
        roomTypeService.save(roomType);
        return Result.success("新增成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody RoomType roomType) {
        roomType.setId(id);
        roomTypeService.update(roomType);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roomTypeService.delete(id);
        return Result.success("删除成功");
    }
}
