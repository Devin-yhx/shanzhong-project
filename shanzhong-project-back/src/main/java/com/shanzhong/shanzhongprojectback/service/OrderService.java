package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.order.*;
import com.shanzhong.shanzhongprojectback.model.entity.Order;
import com.shanzhong.shanzhongprojectback.model.vo.OrderVO;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {

    /**
     * 新增订单
     *
     * @param order 订单对象
     * @return 主键id
     */
    Long addOrder(Order order);

    /**
     * 新增订单（通过请求对象）
     *
     * @param orderAddRequest 添加请求
     * @return 主键id
     */
    Long addOrder(OrderAddRequest orderAddRequest);

    /**
     * 删除订单
     *
     * @param id 主键id
     * @return 是否成功
     */
    boolean deleteOrder(Long id);

    /**
     * 更新订单
     *
     * @param orderUpdateRequest 更新请求
     * @return 是否成功
     */
    boolean updateOrder(OrderUpdateRequest orderUpdateRequest);

    /**
     * 根据ID查询订单
     *
     * @param id 主键id
     * @return 订单对象
     */
    Order getOrderById(Long id);

    /**
     * 获取订单列表
     *
     * @param queryRequest 查询请求
     * @return 订单列表
     */
    List<Order> getOrderList(OrderQueryRequest queryRequest);

    /**
     * 获取订单分页
     *
     * @param queryRequest 查询请求
     * @return 订单分页
     */
    Page<OrderVO> getOrderPage(OrderQueryRequest queryRequest);

    /**
     * 获取订单VO列表
     *
     * @param orderList 订单列表
     * @return 订单VO列表
     */
    List<OrderVO> getOrderVOList(List<Order> orderList);

    /**
     * 执行订单对账
     *
     * @param orderId 订单id
     * @return 是否成功
     */
    boolean reconcileOrder(Long orderId);

    /**
     * Excel批量导入订单
     *
     * @param importRequest 导入请求
     * @return 导入结果
     */
    OrderImportResultDTO importOrders(OrderImportRequest importRequest);

    /**
     * 获取查询条件
     *
     * @param queryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper<Order> getQueryWrapper(OrderQueryRequest queryRequest);

    /**
     * 分页查询订单VO
     *
     * @param queryRequest 查询请求
     * @return 分页订单VO
     */
    Page<OrderVO> getOrderVOPage(OrderQueryRequest queryRequest);

    /**
     * 执行订单匹配与计价
     *
     * @param matchRequest 匹配请求
     * @return 是否成功
     */
    boolean executeMatch(OrderMatchRequest matchRequest);

    /**
     * 撤回订单匹配
     *
     * @param withdrawRequest 撤回请求
     * @return 是否成功
     */
    boolean withdrawMatch(OrderMatchRequest withdrawRequest);
}
