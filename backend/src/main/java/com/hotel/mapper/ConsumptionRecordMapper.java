package com.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.entity.ConsumptionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ConsumptionRecordMapper extends BaseMapper<ConsumptionRecord> {

    @Select("<script>" +
            "SELECT cr.*, ci.guest_name " +
            "FROM consumption_record cr LEFT JOIN check_in_record ci ON cr.check_in_id = ci.id " +
            "<where>" +
            "<if test='checkInId != null'> AND cr.check_in_id = #{checkInId}</if>" +
            "<if test='roomNumber != null and roomNumber != \"\"'> AND cr.room_number LIKE CONCAT('%', #{roomNumber}, '%')</if>" +
            "<if test='category != null and category != \"\"'> AND cr.category = #{category}</if>" +
            "</where>" +
            " ORDER BY cr.created_at DESC" +
            "</script>")
    IPage<ConsumptionRecord> selectPageWithGuest(Page<ConsumptionRecord> page,
                                                  @Param("checkInId") Long checkInId,
                                                  @Param("roomNumber") String roomNumber,
                                                  @Param("category") String category);
}
