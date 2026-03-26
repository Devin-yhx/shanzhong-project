package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.OrderSourceMapper;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.ordersource.OrderSourceUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.OrderSource;
import com.shanzhong.shanzhongprojectback.model.vo.OrderSourceVO;
import com.shanzhong.shanzhongprojectback.service.OrderSourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 19148
 * @description 针对表【orderSource(订单来源字典表)】的数据库操作Service实现
 * @createDate 2026-03-20 14:20:00
 */
@Slf4j
@Service
public class OrderSourceServiceImpl extends ServiceImpl<OrderSourceMapper, OrderSource>
        implements OrderSourceService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrderSource(OrderSource orderSource) {
        if (orderSource == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单来源信息不能为空");
        }

        // 校验来源名称唯一性
        QueryWrapper<OrderSource> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sourceName", orderSource.getSourceName());
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单来源名称已存在");
        }

        orderSource.setEditTime(new Date());
        orderSource.setCreateTime(new Date());
        orderSource.setUpdateTime(new Date());
        orderSource.setStatus(orderSource.getStatus() == null ? 1 : orderSource.getStatus());

        this.save(orderSource);
        return orderSource.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrderSource(OrderSourceAddRequest orderSourceAddRequest) {
        if (orderSourceAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数不能为空");
        }

        OrderSource orderSource = new OrderSource();
        BeanUtils.copyProperties(orderSourceAddRequest, orderSource);
        return addOrderSource(orderSource);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrderSource(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "主键id不能为空");
        }

        OrderSource orderSource = this.getById(id);
        if (orderSource == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单来源不存在");
        }

        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderSource(OrderSourceUpdateRequest orderSourceUpdateRequest) {
        if (orderSourceUpdateRequest == null || orderSourceUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数错误");
        }

        OrderSource orderSource = this.getById(orderSourceUpdateRequest.getId());
        if (orderSource == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单来源不存在");
        }

        // 校验来源名称唯一性（排除当前记录）
        if (orderSourceUpdateRequest.getSourceName() != null && !orderSourceUpdateRequest.getSourceName().equals(orderSource.getSourceName())) {
            QueryWrapper<OrderSource> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("sourceName", orderSourceUpdateRequest.getSourceName());
            queryWrapper.ne("id", orderSourceUpdateRequest.getId());
            long count = this.count(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单来源名称已存在");
            }
        }

        OrderSource updateOrderSource = new OrderSource();
        updateOrderSource.setId(orderSourceUpdateRequest.getId());
        if (orderSourceUpdateRequest.getSourceName() != null) {
            updateOrderSource.setSourceName(orderSourceUpdateRequest.getSourceName());
        }
        if (orderSourceUpdateRequest.getStatus() != null) {
            updateOrderSource.setStatus(orderSourceUpdateRequest.getStatus());
        }
        updateOrderSource.setEditTime(new Date());
        updateOrderSource.setUpdateTime(new Date());

        return this.updateById(updateOrderSource);
    }

    @Override
    public OrderSource getOrderSourceById(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "主键id不能为空");
        }
        return this.getById(id);
    }

    @Override
    public List<OrderSource> getOrderSourceList(OrderSourceQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderSourceQueryRequest();
        }

        QueryWrapper<OrderSource> queryWrapper = new QueryWrapper<>();

        String sourceName = queryRequest.getSourceName();
        Integer status = queryRequest.getStatus();

        if (sourceName != null && !sourceName.trim().isEmpty()) {
            queryWrapper.like("sourceName", sourceName);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.orderByDesc("createTime");
        return this.list(queryWrapper);
    }

    @Override
    public Page<OrderSourceVO> getOrderSourcePage(OrderSourceQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderSourceQueryRequest();
        }

        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();

        Page<OrderSourceVO> page = new Page<>(current, pageSize);
        return page;
    }

    @Override
    public List<OrderSourceVO> getOrderSourceVOList(List<OrderSource> orderSourceList) {
        if (orderSourceList == null || orderSourceList.isEmpty()) {
            return new ArrayList<>();
        }

        return orderSourceList.stream().map(orderSource -> {
            OrderSourceVO vo = new OrderSourceVO();
            BeanUtils.copyProperties(orderSource, vo);

            // 设置状态文本
            if (orderSource.getStatus() != null) {
                if (orderSource.getStatus() == 1) {
                    vo.setStatusText("启用");
                } else {
                    vo.setStatusText("禁用");
                }
            }

            return vo;
        }).collect(Collectors.toList());
    }
}