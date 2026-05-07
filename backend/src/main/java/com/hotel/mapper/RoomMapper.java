package com.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoomMapper extends BaseMapper<Room> {

    @Select("<script>" +
            "SELECT r.*, rt.name as room_type_name, rt.price " +
            "FROM room r LEFT JOIN room_type rt ON r.room_type_id = rt.id " +
            "<where>" +
            "<if test='roomNumber != null and roomNumber != \"\"'> AND r.room_number LIKE CONCAT('%', #{roomNumber}, '%')</if>" +
            "<if test='roomTypeId != null'> AND r.room_type_id = #{roomTypeId}</if>" +
            "<if test='status != null and status != \"\"'> AND r.status = #{status}</if>" +
            "</where>" +
            " ORDER BY r.room_number" +
            "</script>")
    IPage<Room> selectPageWithType(Page<Room> page,
                                   @Param("roomNumber") String roomNumber,
                                   @Param("roomTypeId") Long roomTypeId,
                                   @Param("status") String status);
}
