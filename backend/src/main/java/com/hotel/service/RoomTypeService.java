package com.hotel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.mapper.RoomMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomTypeService {

    private static final Logger log = LoggerFactory.getLogger(RoomTypeService.class);

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Autowired
    private RoomMapper roomMapper;

    public IPage<RoomType> page(int pageNum, int pageSize, String name) {
        LambdaQueryWrapper<RoomType> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(RoomType::getName, name);
        }
        wrapper.orderByAsc(RoomType::getId);
        return roomTypeMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public List<RoomType> listAll() {
        return roomTypeMapper.selectList(
                new LambdaQueryWrapper<RoomType>().eq(RoomType::getStatus, 1).orderByAsc(RoomType::getId));
    }

    public RoomType getById(Long id) {
        return roomTypeMapper.selectById(id);
    }

    public void save(RoomType roomType) {
        Long count = roomTypeMapper.selectCount(
                new LambdaQueryWrapper<RoomType>().eq(RoomType::getName, roomType.getName()));
        if (count > 0) {
            throw new BusinessException("房间类型名称已存在");
        }
        roomTypeMapper.insert(roomType);
        log.info("新增房间类型: {}", roomType.getName());
    }

    public void update(RoomType roomType) {
        RoomType existing = roomTypeMapper.selectById(roomType.getId());
        if (existing == null) {
            throw new BusinessException("房间类型不存在");
        }
        Long count = roomTypeMapper.selectCount(
                new LambdaQueryWrapper<RoomType>()
                        .eq(RoomType::getName, roomType.getName())
                        .ne(RoomType::getId, roomType.getId()));
        if (count > 0) {
            throw new BusinessException("房间类型名称已存在");
        }
        roomTypeMapper.updateById(roomType);
        log.info("更新房间类型: id={}", roomType.getId());
    }

    public void delete(Long id) {
        Long roomCount = roomMapper.selectCount(
                new LambdaQueryWrapper<Room>().eq(Room::getRoomTypeId, id));
        if (roomCount > 0) {
            throw new BusinessException("该房型下有 " + roomCount + " 间客房，无法删除");
        }
        roomTypeMapper.deleteById(id);
        log.info("删除房间类型: id={}", id);
    }
}
