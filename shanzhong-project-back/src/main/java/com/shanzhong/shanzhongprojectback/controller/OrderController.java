package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.DeleteRequest;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.order.*;
import com.shanzhong.shanzhongprojectback.model.entity.Order;
import com.shanzhong.shanzhongprojectback.model.vo.OrderVO;
import com.shanzhong.shanzhongprojectback.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    /**
     * 新增订单
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Long> addOrder(@RequestBody OrderAddRequest addRequest) {
        ThrowUtils.throwIf(addRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(addRequest.getOrderNo() == null || addRequest.getOrderNo().trim().isEmpty(),
                ErrorCode.PARAMS_ERROR, "订单流水号不能为空");

        Long id = orderService.addOrder(addRequest);
        return ResultUtils.success(id);
    }

    /**
     * 删除订单
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> deleteOrder(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        boolean result = orderService.deleteOrder(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 更新订单
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> updateOrder(@RequestBody OrderUpdateRequest updateRequest) {
        if (updateRequest == null || updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        boolean result = orderService.updateOrder(updateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 根据ID查询订单
     */
    @PostMapping("/get")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Order> getOrderById(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        Order order = orderService.getOrderById(deleteRequest.getId());
        return ResultUtils.success(order);
    }

    /**
     * 获取订单列表（不分页）
     */
    @PostMapping("/list")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<List<OrderVO>> getOrderList(@RequestBody OrderQueryRequest queryRequest) {
        List<Order> orderList = orderService.getOrderList(queryRequest);
        List<OrderVO> orderVOList = orderService.getOrderVOList(orderList);
        return ResultUtils.success(orderVOList);
    }

    /**
     * 获取订单分页列表
     */
    @PostMapping("/page")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Page<OrderVO>> getOrderPage(@RequestBody OrderQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderQueryRequest();
        }
        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();
        ThrowUtils.throwIf(current <= 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        Page<OrderVO> orderPage = orderService.getOrderPage(queryRequest);
        return ResultUtils.success(orderPage);
    }

    /**
     * 执行订单对账
     */
    @PostMapping("/reconcile")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> reconcileOrder(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        boolean result = orderService.reconcileOrder(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * Excel批量导入订单
     */
    @PostMapping("/import")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<OrderImportResultDTO> importOrders(@RequestBody OrderImportRequest importRequest) {
        ThrowUtils.throwIf(importRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(importRequest.getFileBase64() == null || importRequest.getFileBase64().trim().isEmpty(),
            ErrorCode.PARAMS_ERROR, "Excel文件不能为空");
        
        OrderImportResultDTO result = orderService.importOrders(importRequest);
        return ResultUtils.success(result);
    }

    /**
     * 执行订单匹配与计价
     */
    @PostMapping("/execute-match")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> executeMatch(@RequestBody OrderMatchRequest matchRequest) {
        ThrowUtils.throwIf(matchRequest == null, ErrorCode.PARAMS_ERROR);

        // 至少需要一种匹配方式
        boolean hasOrderIds = matchRequest.getOrderIds() != null && !matchRequest.getOrderIds().isEmpty();
        boolean hasImportBatchNo = matchRequest.getImportBatchNo() != null && !matchRequest.getImportBatchNo().trim().isEmpty();
        boolean hasBillMonth = matchRequest.getBillMonth() != null && !matchRequest.getBillMonth().trim().isEmpty();

        if (!hasOrderIds && !hasImportBatchNo && !hasBillMonth) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,
                    "请指定订单ID列表、导入批次号或账期月份中的至少一种匹配方式");
        }

        boolean result = orderService.executeMatch(matchRequest);
        return ResultUtils.success(result);
    }

    /**
     * 撤回订单匹配
     */
    @PostMapping("/withdraw-match")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> withdrawMatch(@RequestBody OrderMatchRequest withdrawRequest) {
        ThrowUtils.throwIf(withdrawRequest == null, ErrorCode.PARAMS_ERROR);

        // 至少需要一种匹配方式
        boolean hasOrderIds = withdrawRequest.getOrderIds() != null && !withdrawRequest.getOrderIds().isEmpty();
        boolean hasImportBatchNo = withdrawRequest.getImportBatchNo() != null && !withdrawRequest.getImportBatchNo().trim().isEmpty();
        boolean hasBillMonth = withdrawRequest.getBillMonth() != null && !withdrawRequest.getBillMonth().trim().isEmpty();

        if (!hasOrderIds && !hasImportBatchNo && !hasBillMonth) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,
                    "请指定订单ID列表、导入批次号或账期月份中的至少一种匹配方式");
        }

        boolean result = orderService.withdrawMatch(withdrawRequest);
        return ResultUtils.success(result);
    }

    /**
     * 获取所有订单列表（简单查询）
     */
    @PostMapping("/list/all")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<List<OrderVO>> listAllOrders(@RequestBody OrderQueryRequest queryRequest) {
        List<Order> orderList = orderService.list(orderService.getQueryWrapper(queryRequest));
        List<OrderVO> orderVOList = orderService.getOrderVOList(orderList);
        return ResultUtils.success(orderVOList);
    }
}