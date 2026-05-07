package com.hotel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.entity.CheckInRecord;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.mapper.CheckInRecordMapper;
import com.hotel.mapper.RoomMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomService.class);

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Autowired
    private CheckInRecordMapper checkInRecordMapper;

    public IPage<Room> page(int pageNum, int pageSize, String roomNumber, Long roomTypeId, String status) {
        return roomMapper.selectPageWithType(new Page<>(pageNum, pageSize), roomNumber, roomTypeId, status);
    }

    public List<Room> listAvailable(Long roomTypeId) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getStatus, "AVAILABLE");
        if (roomTypeId != null) {
            wrapper.eq(Room::getRoomTypeId, roomTypeId);
        }
        wrapper.orderByAsc(Room::getRoomNumber);
        List<Room> rooms = roomMapper.selectList(wrapper);
        for (Room room : rooms) {
            RoomType rt = roomTypeMapper.selectById(room.getRoomTypeId());
            if (rt != null) {
                room.setRoomTypeName(rt.getName());
                room.setPrice(rt.getPrice());
            }
        }
        return rooms;
    }

    public Room getById(Long id) {
        Room room = roomMapper.selectById(id);
        if (room != null) {
            RoomType rt = roomTypeMapper.selectById(room.getRoomTypeId());
            if (rt != null) {
                room.setRoomTypeName(rt.getName());
                room.setPrice(rt.getPrice());
            }
        }
        return room;
    }

    public void save(Room room) {
        Long count = roomMapper.selectCount(
                new LambdaQueryWrapper<Room>().eq(Room::getRoomNumber, room.getRoomNumber()));
        if (count > 0) {
            throw new BusinessException("房间号已存在");
        }
        RoomType rt = roomTypeMapper.selectById(room.getRoomTypeId());
        if (rt == null) {
            throw new BusinessException("房间类型不存在");
        }
        if (room.getStatus() == null) {
            room.setStatus("AVAILABLE");
        }
        roomMapper.insert(room);
        log.info("新增房间: {}", room.getRoomNumber());
    }

    public void update(Room room) {
        Room existing = roomMapper.selectById(room.getId());
        if (existing == null) {
            throw new BusinessException("房间不存在");
        }
        if (room.getRoomNumber() != null) {
            Long count = roomMapper.selectCount(
                    new LambdaQueryWrapper<Room>()
                            .eq(Room::getRoomNumber, room.getRoomNumber())
                            .ne(Room::getId, room.getId()));
            if (count > 0) {
                throw new BusinessException("房间号已存在");
            }
        }
        roomMapper.updateById(room);
        log.info("更新房间: id={}", room.getId());
    }

    public void delete(Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        if ("OCCUPIED".equals(room.getStatus())) {
            throw new BusinessException("该房间当前有客人入住，无法删除");
        }
        Long checkInCount = checkInRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckInRecord>()
                        .eq(CheckInRecord::getRoomId, id)
                        .eq(CheckInRecord::getStatus, "CHECKED_IN"));
        if (checkInCount > 0) {
            throw new BusinessException("该房间有关联的入住记录，无法删除");
        }
        roomMapper.deleteById(id);
        log.info("删除房间: id={}", id);
    }
}
