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
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.OrderSource;
import com.shanzhong.shanzhongprojectback.model.vo.OrderSourceVO;
import com.shanzhong.shanzhongprojectback.service.OrderSourceService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 订单来源控制器
 */
@RestController
@RequestMapping("/order-source")
public class OrderSourceController {

    @Resource
    private OrderSourceService orderSourceService;

    /**
     * 新增订单来源
     */
    @PostMapping("/add")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Long> addOrderSource(@RequestBody OrderSourceAddRequest addRequest) {
        ThrowUtils.throwIf(addRequest == null, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(addRequest.getSourceName() == null || addRequest.getSourceName().trim().isEmpty(),
                ErrorCode.PARAMS_ERROR, "来源名称不能为空");

        Long id = orderSourceService.addOrderSource(addRequest);
        return ResultUtils.success(id);
    }

    /**
     * 删除订单来源
     */
    @PostMapping("/delete")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> deleteOrderSource(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        boolean result = orderSourceService.deleteOrderSource(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 更新订单来源
     */
    @PostMapping("/update")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> updateOrderSource(@RequestBody OrderSourceUpdateRequest updateRequest) {
        if (updateRequest == null || updateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        ThrowUtils.throwIf(updateRequest.getSourceName() == null || updateRequest.getSourceName().trim().isEmpty(),
                ErrorCode.PARAMS_ERROR, "来源名称不能为空");

        boolean result = orderSourceService.updateOrderSource(updateRequest);
        return ResultUtils.success(result);
    }

    /**
     * 根据ID查询订单来源
     */
    @PostMapping("/get")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<OrderSource> getOrderSourceById(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        OrderSource orderSource = orderSourceService.getOrderSourceById(deleteRequest.getId());
        return ResultUtils.success(orderSource);
    }

    /**
     * 获取订单来源列表（不分页）
     */
    @PostMapping("/list")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<List<OrderSourceVO>> getOrderSourceList(@RequestBody OrderSourceQueryRequest queryRequest) {
        List<OrderSource> orderSourceList = orderSourceService.getOrderSourceList(queryRequest);
        List<OrderSourceVO> orderSourceVOList = orderSourceService.getOrderSourceVOList(orderSourceList);
        return ResultUtils.success(orderSourceVOList);
    }

    /**
     * 获取订单来源分页列表
     */
    @PostMapping("/page")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<OrderSourceVO>> getOrderSourcePage(@RequestBody OrderSourceQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderSourceQueryRequest();
        }
        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();
        ThrowUtils.throwIf(current <= 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR);

        Page<OrderSourceVO> orderSourcePage = orderSourceService.getOrderSourcePage(queryRequest);
        return ResultUtils.success(orderSourcePage);
    }
}