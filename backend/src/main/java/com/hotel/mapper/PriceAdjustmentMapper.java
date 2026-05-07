package com.hotel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.entity.PriceAdjustment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PriceAdjustmentMapper extends BaseMapper<PriceAdjustment> {

    @Select("<script>" +
            "SELECT pa.*, rt.name as room_type_name " +
            "FROM price_adjustment pa LEFT JOIN room_type rt ON pa.room_type_id = rt.id " +
            "<where>" +
            "<if test='roomTypeId != null'> AND pa.room_type_id = #{roomTypeId}</if>" +
            "</where>" +
            " ORDER BY pa.created_at DESC" +
            "</script>")
    IPage<PriceAdjustment> selectPageWithTypeName(Page<PriceAdjustment> page,
                                                   @Param("roomTypeId") Long roomTypeId);
}
