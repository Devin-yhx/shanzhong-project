package com.shanzhong.shanzhongprojectback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.model.dto.order.OrderQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Order;
import com.shanzhong.shanzhongprojectback.model.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author 19148
 * @description 针对表【order(核对单/对账单明细表)】的数据库操作Mapper
 * @createDate 2026-03-20 14:22:00
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 分页查询订单VO
     * @param page 分页参数
     * @param query 查询条件
     * @return 分页订单VO
     */
    Page<OrderVO> selectOrderVOPage(Page<OrderVO> page,
                                    @Param("query") OrderQueryRequest query);
}