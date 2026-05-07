package com.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.entity.RenewalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RenewalRecordMapper extends BaseMapper<RenewalRecord> {

    @Select("<script>" +
            "SELECT rr.*, ci.guest_name, ci.room_number " +
            "FROM renewal_record rr LEFT JOIN check_in_record ci ON rr.check_in_id = ci.id " +
            "<where>" +
            "<if test='checkInId != null'> AND rr.check_in_id = #{checkInId}</if>" +
            "</where>" +
            " ORDER BY rr.created_at DESC" +
            "</script>")
    IPage<RenewalRecord> selectPageWithGuest(Page<RenewalRecord> page,
                                              @Param("checkInId") Long checkInId);
}
