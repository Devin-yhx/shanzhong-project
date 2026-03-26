package com.shanzhong.shanzhongprojectback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shanzhong.shanzhongprojectback.model.entity.OrderSource;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author 19148
 * @description 针对表【orderSource(订单来源字典表)】的数据库操作Mapper
 * @createDate 2026-03-20 14:20:00
 */
@Mapper
public interface OrderSourceMapper extends BaseMapper<OrderSource> {

}