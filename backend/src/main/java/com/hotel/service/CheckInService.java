package com.hotel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.BusinessException;
import com.hotel.dto.CheckInDTO;
import com.hotel.dto.ConsumptionDTO;
import com.hotel.dto.RenewalDTO;
import com.hotel.entity.*;
import com.hotel.mapper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CheckInService {

    private static final Logger log = LoggerFactory.getLogger(CheckInService.class);
    private static final BigDecimal DEPOSIT_RATIO = new BigDecimal("1.5");

    @Autowired
    private CheckInRecordMapper checkInRecordMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Autowired
    private RenewalRecordMapper renewalRecordMapper;

    @Autowired
    private ConsumptionRecordMapper consumptionRecordMapper;

    @Transactional
    public CheckInRecord checkIn(CheckInDTO dto) {
        Room room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        if (!"AVAILABLE".equals(room.getStatus())) {
            throw new BusinessException("该房间当前不可入住");
        }
        RoomType roomType = roomTypeMapper.selectById(room.getRoomTypeId());
        if (roomType == null) {
            throw new BusinessException("房间类型不存在");
        }

        BigDecimal price = roomType.getPrice();
        BigDecimal deposit = price.multiply(DEPOSIT_RATIO)
                .multiply(new BigDecimal(dto.getPlannedDays()))
                .setScale(2, RoundingMode.HALF_UP);

        LocalDateTime checkInTime = LocalDateTime.now();
        LocalDateTime expectedCheckoutTime = checkInTime.plusDays(dto.getPlannedDays())
                .withHour(12).withMinute(0).withSecond(0);

        CheckInRecord record = new CheckInRecord();
        record.setGuestName(dto.getGuestName());
        record.setIdCard(dto.getIdCard());
        record.setPhone(dto.getPhone());
        record.setRoomId(dto.getRoomId());
        record.setRoomNumber(room.getRoomNumber());
        record.setRoomTypeName(roomType.getName());
        record.setCheckInPrice(price);
        record.setPlannedDays(dto.getPlannedDays());
        record.setDeposit(deposit);
        record.setDepositBalance(deposit);
        record.setCheckInTime(checkInTime);
        record.setExpectedCheckoutTime(expectedCheckoutTime);
        record.setStatus("CHECKED_IN");
        record.setTotalConsumption(BigDecimal.ZERO);
        checkInRecordMapper.insert(record);

        room.setStatus("OCCUPIED");
        roomMapper.updateById(room);

        log.info("客人入住: 姓名={}, 房间={}, 押金={}元", dto.getGuestName(), room.getRoomNumber(), deposit);
        return record;
    }

    public IPage<CheckInRecord> page(int pageNum, int pageSize, String status, String roomNumber,
                                      String guestName, Long roomTypeId, String startDate, String endDate) {
        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CheckInRecord::getStatus, status);
        }
        if (roomNumber != null && !roomNumber.isEmpty()) {
            wrapper.like(CheckInRecord::getRoomNumber, roomNumber);
        }
        if (guestName != null && !guestName.isEmpty()) {
            wrapper.like(CheckInRecord::getGuestName, guestName);
        }
        if (roomTypeId != null) {
            List<Room> rooms = roomMapper.selectList(
                    new LambdaQueryWrapper<Room>().eq(Room::getRoomTypeId, roomTypeId));
            if (rooms.isEmpty()) {
                return new Page<>(pageNum, pageSize);
            }
            wrapper.in(CheckInRecord::getRoomId, rooms.stream().map(Room::getId).toArray());
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(CheckInRecord::getCheckInTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(CheckInRecord::getCheckInTime, endDate + " 23:59:59");
        }
        wrapper.orderByDesc(CheckInRecord::getCheckInTime);
        return checkInRecordMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public CheckInRecord getById(Long id) {
        return checkInRecordMapper.selectById(id);
    }

    public List<CheckInRecord> listCheckedIn() {
        return checkInRecordMapper.selectList(
                new LambdaQueryWrapper<CheckInRecord>()
                        .eq(CheckInRecord::getStatus, "CHECKED_IN")
                        .orderByDesc(CheckInRecord::getCheckInTime));
    }

    @Transactional
    public Map<String, Object> renew(RenewalDTO dto) {
        CheckInRecord record = checkInRecordMapper.selectById(dto.getCheckInId());
        if (record == null) {
            throw new BusinessException("入住记录不存在");
        }
        if (!"CHECKED_IN".equals(record.getStatus())) {
            throw new BusinessException("该客人已退房，无法续房");
        }

        BigDecimal requiredDeposit = record.getCheckInPrice()
                .multiply(DEPOSIT_RATIO)
                .multiply(new BigDecimal(dto.getExtraDays()))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal extraDeposit = BigDecimal.ZERO;
        BigDecimal minRequired = BigDecimal.ZERO;
        if (record.getDepositBalance().compareTo(requiredDeposit) < 0) {
            minRequired = requiredDeposit.subtract(record.getDepositBalance());
            extraDeposit = minRequired;
        }

        if (dto.getExtraDeposit() != null && dto.getExtraDeposit().compareTo(BigDecimal.ZERO) > 0) {
            if (dto.getExtraDeposit().compareTo(minRequired) < 0) {
                throw new BusinessException("补缴押金不足，至少需要补缴 " + minRequired + " 元");
            }
            extraDeposit = dto.getExtraDeposit();
        } else if (minRequired.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("押金余额不足，需补缴至少 " + minRequired + " 元");
        }

        LocalDateTime newExpectedCheckout = record.getExpectedCheckoutTime().plusDays(dto.getExtraDays());

        RenewalRecord renewal = new RenewalRecord();
        renewal.setCheckInId(dto.getCheckInId());
        renewal.setExtraDays(dto.getExtraDays());
        renewal.setExtraDeposit(extraDeposit);
        renewal.setNewExpectedCheckoutTime(newExpectedCheckout);
        renewalRecordMapper.insert(renewal);

        record.setPlannedDays(record.getPlannedDays() + dto.getExtraDays());
        record.setExpectedCheckoutTime(newExpectedCheckout);
        record.setDeposit(record.getDeposit().add(extraDeposit));
        record.setDepositBalance(record.getDepositBalance().add(extraDeposit));
        checkInRecordMapper.updateById(record);

        log.info("续房: 客人={}, 房间={}, 续{}天, 补缴押金={}元",
                record.getGuestName(), record.getRoomNumber(), dto.getExtraDays(), extraDeposit);

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("extraDeposit", extraDeposit);
        result.put("requiredDeposit", requiredDeposit);
        return result;
    }

    public Map<String, Object> calculateRenewal(Long checkInId, int extraDays) {
        CheckInRecord record = checkInRecordMapper.selectById(checkInId);
        if (record == null) {
            throw new BusinessException("入住记录不存在");
        }
        BigDecimal requiredDeposit = record.getCheckInPrice()
                .multiply(DEPOSIT_RATIO)
                .multiply(new BigDecimal(extraDays))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal extraDeposit = BigDecimal.ZERO;
        if (record.getDepositBalance().compareTo(requiredDeposit) < 0) {
            extraDeposit = requiredDeposit.subtract(record.getDepositBalance());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("requiredDeposit", requiredDeposit);
        result.put("depositBalance", record.getDepositBalance());
        result.put("extraDeposit", extraDeposit);
        result.put("needTopUp", extraDeposit.compareTo(BigDecimal.ZERO) > 0);
        return result;
    }

    @Transactional
    public void consume(ConsumptionDTO dto) {
        CheckInRecord record = checkInRecordMapper.selectById(dto.getCheckInId());
        if (record == null) {
            throw new BusinessException("入住记录不存在");
        }
        if (!"CHECKED_IN".equals(record.getStatus())) {
            throw new BusinessException("该客人已退房，无法消费");
        }
        if (record.getDepositBalance().compareTo(dto.getAmount()) < 0) {
            throw new BusinessException("押金余额不足，当前余额: " + record.getDepositBalance() + "元");
        }

        ConsumptionRecord consumption = new ConsumptionRecord();
        consumption.setCheckInId(dto.getCheckInId());
        consumption.setRoomNumber(record.getRoomNumber());
        consumption.setCategory(dto.getCategory());
        consumption.setDescription(dto.getDescription());
        consumption.setAmount(dto.getAmount());
        consumptionRecordMapper.insert(consumption);

        record.setDepositBalance(record.getDepositBalance().subtract(dto.getAmount()));
        record.setTotalConsumption(record.getTotalConsumption().add(dto.getAmount()));
        checkInRecordMapper.updateById(record);

        log.info("消费记录: 客人={}, 房间={}, 类别={}, 金额={}元",
                record.getGuestName(), record.getRoomNumber(), dto.getCategory(), dto.getAmount());
    }

    @Transactional
    public Map<String, Object> checkOut(Long checkInId) {
        CheckInRecord record = checkInRecordMapper.selectById(checkInId);
        if (record == null) {
            throw new BusinessException("入住记录不存在");
        }
        if (!"CHECKED_IN".equals(record.getStatus())) {
            throw new BusinessException("该客人已退房");
        }

        BigDecimal totalConsumption = record.getTotalConsumption();
        BigDecimal roomCharge = record.getCheckInPrice()
                .multiply(new BigDecimal(record.getPlannedDays()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCost = roomCharge.add(totalConsumption);
        BigDecimal refund = record.getDeposit().subtract(totalCost);
        if (refund.compareTo(BigDecimal.ZERO) < 0) {
            refund = BigDecimal.ZERO;
        }

        record.setStatus("CHECKED_OUT");
        record.setActualCheckoutTime(LocalDateTime.now());
        record.setRefundAmount(refund);
        record.setDepositBalance(BigDecimal.ZERO);
        checkInRecordMapper.updateById(record);

        Room room = roomMapper.selectById(record.getRoomId());
        if (room != null) {
            room.setStatus("AVAILABLE");
            roomMapper.updateById(room);
        }

        log.info("客人退房: 姓名={}, 房间={}, 退还押金={}元",
                record.getGuestName(), record.getRoomNumber(), refund);

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("roomCharge", roomCharge);
        result.put("totalConsumption", totalConsumption);
        result.put("totalCost", totalCost);
        result.put("deposit", record.getDeposit());
        result.put("refund", refund);
        return result;
    }

    public Map<String, Object> getCheckOutPreview(Long checkInId) {
        CheckInRecord record = checkInRecordMapper.selectById(checkInId);
        if (record == null) {
            throw new BusinessException("入住记录不存在");
        }

        BigDecimal roomCharge = record.getCheckInPrice()
                .multiply(new BigDecimal(record.getPlannedDays()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCost = roomCharge.add(record.getTotalConsumption());
        BigDecimal refund = record.getDeposit().subtract(totalCost);
        if (refund.compareTo(BigDecimal.ZERO) < 0) {
            refund = BigDecimal.ZERO;
        }

        List<ConsumptionRecord> consumptions = consumptionRecordMapper.selectList(
                new LambdaQueryWrapper<ConsumptionRecord>()
                        .eq(ConsumptionRecord::getCheckInId, checkInId)
                        .orderByDesc(ConsumptionRecord::getCreatedAt));

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("roomCharge", roomCharge);
        result.put("totalConsumption", record.getTotalConsumption());
        result.put("totalCost", totalCost);
        result.put("deposit", record.getDeposit());
        result.put("refund", refund);
        result.put("consumptions", consumptions);
        return result;
    }
}
