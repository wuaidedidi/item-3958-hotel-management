package com.hotel.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hotel.common.Result;
import com.hotel.entity.Room;
import com.hotel.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping("/page")
    public Result<IPage<Room>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String roomNumber,
            @RequestParam(required = false) Long roomTypeId,
            @RequestParam(required = false) String status) {
        return Result.success(roomService.page(pageNum, pageSize, roomNumber, roomTypeId, status));
    }

    @GetMapping("/available")
    public Result<List<Room>> listAvailable(@RequestParam(required = false) Long roomTypeId) {
        return Result.success(roomService.listAvailable(roomTypeId));
    }

    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        return Result.success(roomService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Room room) {
        roomService.save(room);
        return Result.success("新增成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Room room) {
        room.setId(id);
        roomService.update(room);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roomService.delete(id);
        return Result.success("删除成功");
    }
}
