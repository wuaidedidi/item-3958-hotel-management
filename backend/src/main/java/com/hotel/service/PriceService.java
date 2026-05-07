package com.hotel.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.dto.PriceAdjustDTO;
import com.hotel.entity.PriceAdjustment;
import com.hotel.entity.RoomType;
import com.hotel.mapper.PriceAdjustmentMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PriceService {

    private static final Logger log = LoggerFactory.getLogger(PriceService.class);

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Autowired
    private PriceAdjustmentMapper priceAdjustmentMapper;

    @Transactional
    public void adjustPrice(PriceAdjustDTO dto, String operator) {
        RoomType roomType = roomTypeMapper.selectById(dto.getRoomTypeId());
        if (roomType == null) {
            throw new BusinessException("房间类型不存在");
        }
        if (roomType.getPrice().compareTo(dto.getNewPrice()) == 0) {
            throw new BusinessException("新价格与当前价格相同，无需调整");
        }

        PriceAdjustment adjustment = new PriceAdjustment();
        adjustment.setRoomTypeId(dto.getRoomTypeId());
        adjustment.setOldPrice(roomType.getPrice());
        adjustment.setNewPrice(dto.getNewPrice());
        adjustment.setReason(dto.getReason());
        adjustment.setOperator(operator);
        priceAdjustmentMapper.insert(adjustment);

        roomType.setPrice(dto.getNewPrice());
        roomTypeMapper.updateById(roomType);

        log.info("房价调整: 类型={}, {}->{}元, 操作人={}",
                roomType.getName(), adjustment.getOldPrice(), dto.getNewPrice(), operator);
    }

    public IPage<PriceAdjustment> page(int pageNum, int pageSize, Long roomTypeId) {
        return priceAdjustmentMapper.selectPageWithTypeName(
                new Page<>(pageNum, pageSize), roomTypeId);
    }
}
