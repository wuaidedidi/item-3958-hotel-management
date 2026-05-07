package com.hotel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hotel.entity.CheckInRecord;
import com.hotel.entity.ConsumptionRecord;
import com.hotel.entity.Room;
import com.hotel.entity.RoomType;
import com.hotel.mapper.CheckInRecordMapper;
import com.hotel.mapper.ConsumptionRecordMapper;
import com.hotel.mapper.RoomMapper;
import com.hotel.mapper.RoomTypeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private RoomTypeMapper roomTypeMapper;

    @Autowired
    private CheckInRecordMapper checkInRecordMapper;

    @Autowired
    private ConsumptionRecordMapper consumptionRecordMapper;

    public Map<String, Object> getDashboard() {
        Map<String, Object> result = new HashMap<>();

        List<Room> allRooms = roomMapper.selectList(null);
        long totalRooms = allRooms.size();
        long occupied = allRooms.stream().filter(r -> "OCCUPIED".equals(r.getStatus())).count();
        long available = allRooms.stream().filter(r -> "AVAILABLE".equals(r.getStatus())).count();
        long maintenance = allRooms.stream().filter(r -> "MAINTENANCE".equals(r.getStatus())).count();

        result.put("totalRooms", totalRooms);
        result.put("occupied", occupied);
        result.put("available", available);
        result.put("maintenance", maintenance);
        result.put("occupancyRate", totalRooms > 0 ? String.format("%.1f", (double) occupied / totalRooms * 100) : "0");

        long checkedInCount = checkInRecordMapper.selectCount(
                new LambdaQueryWrapper<CheckInRecord>().eq(CheckInRecord::getStatus, "CHECKED_IN"));
        result.put("currentGuests", checkedInCount);

        List<CheckInRecord> allRecords = checkInRecordMapper.selectList(null);
        BigDecimal totalRevenue = allRecords.stream()
                .filter(r -> "CHECKED_OUT".equals(r.getStatus()))
                .map(r -> r.getCheckInPrice().multiply(new BigDecimal(r.getPlannedDays())).add(r.getTotalConsumption()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("totalRevenue", totalRevenue);

        List<RoomType> roomTypes = roomTypeMapper.selectList(null);
        List<Map<String, Object>> typeStats = new ArrayList<>();
        for (RoomType rt : roomTypes) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("name", rt.getName());
            stat.put("price", rt.getPrice());
            long typeRoomCount = allRooms.stream()
                    .filter(r -> r.getRoomTypeId().equals(rt.getId())).count();
            long typeOccupied = allRooms.stream()
                    .filter(r -> r.getRoomTypeId().equals(rt.getId()) && "OCCUPIED".equals(r.getStatus())).count();
            stat.put("total", typeRoomCount);
            stat.put("occupied", typeOccupied);
            stat.put("available", typeRoomCount - typeOccupied);
            typeStats.add(stat);
        }
        result.put("roomTypeStats", typeStats);

        return result;
    }

    public Map<String, Object> query(String startDate, String endDate, Long roomTypeId, String roomNumber) {
        Map<String, Object> result = new HashMap<>();

        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(CheckInRecord::getCheckInTime, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(CheckInRecord::getCheckInTime, endDate + " 23:59:59");
        }
        if (roomNumber != null && !roomNumber.isEmpty()) {
            wrapper.like(CheckInRecord::getRoomNumber, roomNumber);
        }
        if (roomTypeId != null) {
            List<Room> rooms = roomMapper.selectList(
                    new LambdaQueryWrapper<Room>().eq(Room::getRoomTypeId, roomTypeId));
            if (!rooms.isEmpty()) {
                wrapper.in(CheckInRecord::getRoomId, rooms.stream().map(Room::getId).collect(Collectors.toList()));
            } else {
                result.put("records", Collections.emptyList());
                result.put("totalIncome", BigDecimal.ZERO);
                result.put("totalConsumption", BigDecimal.ZERO);
                result.put("totalCheckIns", 0);
                return result;
            }
        }
        wrapper.orderByDesc(CheckInRecord::getCheckInTime);

        List<CheckInRecord> records = checkInRecordMapper.selectList(wrapper);

        BigDecimal totalIncome = records.stream()
                .map(r -> r.getCheckInPrice().multiply(new BigDecimal(r.getPlannedDays())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalConsumption = records.stream()
                .map(CheckInRecord::getTotalConsumption)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        result.put("records", records);
        result.put("totalIncome", totalIncome);
        result.put("totalConsumption", totalConsumption);
        result.put("totalCheckIns", records.size());

        return result;
    }
}
