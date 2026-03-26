package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.OrderSource;
import com.shanzhong.shanzhongprojectback.model.vo.OrderSourceVO;

import java.util.List;

/**
 * 订单来源服务接口
 */
public interface OrderSourceService {

    /**
     * 新增订单来源
     *
     * @param orderSource 订单来源对象
     * @return 主键id
     */
    Long addOrderSource(OrderSource orderSource);

    /**
     * 新增订单来源（通过请求对象）
     *
     * @param orderSourceAddRequest 添加请求
     * @return 主键id
     */
    Long addOrderSource(OrderSourceAddRequest orderSourceAddRequest);

    /**
     * 删除订单来源
     *
     * @param id 主键id
     * @return 是否成功
     */
    boolean deleteOrderSource(Long id);

    /**
     * 更新订单来源
     *
     * @param orderSourceUpdateRequest 更新请求
     * @return 是否成功
     */
    boolean updateOrderSource(OrderSourceUpdateRequest orderSourceUpdateRequest);

    /**
     * 根据ID查询订单来源
     *
     * @param id 主键id
     * @return 订单来源对象
     */
    OrderSource getOrderSourceById(Long id);

    /**
     * 获取订单来源列表
     *
     * @param queryRequest 查询请求
     * @return 订单来源列表
     */
    List<OrderSource> getOrderSourceList(OrderSourceQueryRequest queryRequest);

    /**
     * 获取订单来源分页
     *
     * @param queryRequest 查询请求
     * @return 订单来源分页
     */
    Page<OrderSourceVO> getOrderSourcePage(OrderSourceQueryRequest queryRequest);

    /**
     * 获取订单来源VO列表
     *
     * @param orderSourceList 订单来源列表
     * @return 订单来源VO列表
     */
    List<OrderSourceVO> getOrderSourceVOList(List<OrderSource> orderSourceList);
}