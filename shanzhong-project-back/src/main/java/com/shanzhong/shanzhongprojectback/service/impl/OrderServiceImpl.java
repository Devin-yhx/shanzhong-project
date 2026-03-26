package com.shanzhong.shanzhongprojectback.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.*;
import com.shanzhong.shanzhongprojectback.model.dto.order.*;
import com.shanzhong.shanzhongprojectback.model.entity.*;
import com.shanzhong.shanzhongprojectback.model.enums.MatchStatusEnum;
import com.shanzhong.shanzhongprojectback.model.enums.ReconcileStatusEnum;
import com.shanzhong.shanzhongprojectback.model.enums.StatementStatusEnum;
import com.shanzhong.shanzhongprojectback.model.vo.OrderVO;
import com.shanzhong.shanzhongprojectback.service.OrderService;
import com.shanzhong.shanzhongprojectback.service.StatementDetailService;
import com.shanzhong.shanzhongprojectback.utils.UserContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.Base64;
import java.util.stream.Collectors;

/**
 * @author 19148
 * @description 针对表【order(核对单/对账单明细表)】的数据库操作Service实现
 * @createDate 2026-03-20 14:24:00
 */
@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order>
        implements OrderService {

    @Resource
    private OutletMapper outletMapper;

    @Resource
    private OrderSourceMapper orderSourceMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private OutletPriceMappingMapper outletPriceMappingMapper;

    @Resource
    private PriceTemplateDetailMapper priceTemplateDetailMapper;

    @Resource
    private StatementMapper statementMapper;

    @Resource
    private StatementDetailService statementDetailService;

    @Resource
    private UserContextUtils userContextUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrder(Order order) {
        if (order == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单信息不能为空");
        }

        // 校验订单流水号唯一性
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("orderNo", order.getOrderNo());
        queryWrapper.eq("isDelete", 0);
        long count = this.count(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单流水号已存在");
        }

        // 校验网点
        if (order.getOutletId() != null) {
            Outlet outlet = outletMapper.selectById(order.getOutletId());
            if (outlet == null || outlet.getIsDelete() == 1 || outlet.getStatus() == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "网点不存在或已停用");
            }
            // 如果 outletName 为空，从网点表获取
            if (order.getOutletName() == null || order.getOutletName().trim().isEmpty()) {
                order.setOutletName(outlet.getOutletName());
            }
        }

        // 校验订单来源
        if (order.getSourceId() != null) {
            OrderSource orderSource = orderSourceMapper.selectById(order.getSourceId());
            if (orderSource == null || orderSource.getStatus() == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单来源不存在或已禁用");
            }
            // 如果 sourceName 为空，从订单来源表获取
            if (order.getSourceName() == null || order.getSourceName().trim().isEmpty()) {
                order.setSourceName(orderSource.getSourceName());
            }
        }

        // 校验商品
        if (order.getProductId() != null) {
            Product product = productMapper.selectById(order.getProductId());
            if (product == null || product.getIsDelete() == 1 || product.getStatus() == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "商品不存在或已下架");
            }
            // 如果 modelName 为空，从商品表获取
            if (order.getModelName() == null || order.getModelName().trim().isEmpty()) {
                order.setModelName(product.getModelName());
            }
        }

        // 校验总金额
        if (order.getTotalAmount() == null) {
            order.setTotalAmount(BigDecimal.ZERO);
        }

        // 设置默认值
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            order.setQuantity(1);
        }
        if (order.getMatchStatus() == null || order.getMatchStatus().trim().isEmpty()) {
            order.setMatchStatus(MatchStatusEnum.UNMATCHED.getCode());
        }
        order.setReconcileStatus(order.getReconcileStatus() == null ? ReconcileStatusEnum.UNCHECKED.getCode() : order.getReconcileStatus());
        
        // 设置创建者和编辑者ID（从当前登录用户获取）
        User currentUser = userContextUtils.getCurrentUser();
        order.setCreatorId(currentUser.getId());
        order.setEditorId(currentUser.getId());
        
        order.setEditTime(new Date());
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());

        this.save(order);
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrder(OrderAddRequest orderAddRequest) {
        if (orderAddRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数不能为空");
        }
        if (orderAddRequest.getOrderNo() == null || orderAddRequest.getOrderNo().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单流水号不能为空");
        }
        if (orderAddRequest.getApplyMonth() == null || orderAddRequest.getApplyMonth().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "核对月份不能为空");
        }

        Order order = new Order();
        BeanUtils.copyProperties(orderAddRequest, order);
        return addOrder(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrder(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "主键id不能为空");
        }

        Order order = this.getById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }

        // 校验核对状态：已核对的订单无法删除
        if (order.getReconcileStatus() != null && order.getReconcileStatus().equals(ReconcileStatusEnum.CONFIRMED.getCode())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单已核对，无法删除");
        }

        // 使用 MyBatis-Plus 的逻辑删除方法
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrder(OrderUpdateRequest orderUpdateRequest) {
        if (orderUpdateRequest == null || orderUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数错误");
        }

        Order order = this.getById(orderUpdateRequest.getId());
        if (order == null || order.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }

        // 校验核对状态：已核对的订单无法修改
        if (order.getReconcileStatus() != null && order.getReconcileStatus().equals(ReconcileStatusEnum.CONFIRMED.getCode())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单已核对，无法修改");
        }

        // 校验订单流水号唯一性（排除当前记录）
        if (orderUpdateRequest.getOrderNo() != null && !orderUpdateRequest.getOrderNo().equals(order.getOrderNo())) {
            QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("orderNo", orderUpdateRequest.getOrderNo());
            queryWrapper.eq("isDelete", 0);
            queryWrapper.ne("id", orderUpdateRequest.getId());
            long count = this.count(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单流水号已存在");
            }
        }

        // 校验网点
        if (orderUpdateRequest.getOutletId() != null) {
            Outlet outlet = outletMapper.selectById(orderUpdateRequest.getOutletId());
            if (outlet == null || outlet.getIsDelete() == 1 || outlet.getStatus() == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "网点不存在或已停用");
            }
            // 如果 outletName 为空，从网点表获取
            if (orderUpdateRequest.getOutletName() == null || orderUpdateRequest.getOutletName().trim().isEmpty()) {
                orderUpdateRequest.setOutletName(outlet.getOutletName());
            }
        }

        // 校验订单来源
        if (orderUpdateRequest.getSourceId() != null) {
            OrderSource orderSource = orderSourceMapper.selectById(orderUpdateRequest.getSourceId());
            if (orderSource == null || orderSource.getStatus() == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单来源不存在或已禁用");
            }
            // 如果 sourceName 为空，从订单来源表获取
            if (orderUpdateRequest.getSourceName() == null || orderUpdateRequest.getSourceName().trim().isEmpty()) {
                orderUpdateRequest.setSourceName(orderSource.getSourceName());
            }
        }

        // 校验商品
        if (orderUpdateRequest.getProductId() != null) {
            Product product = productMapper.selectById(orderUpdateRequest.getProductId());
            if (product == null || product.getIsDelete() == 1 || product.getStatus() == 0) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "商品不存在或已下架");
            }
            // 如果 modelName 为空，从商品表获取
            if (orderUpdateRequest.getModelName() == null || orderUpdateRequest.getModelName().trim().isEmpty()) {
                orderUpdateRequest.setModelName(product.getModelName());
            }
        }

        // 校验总金额
        if (orderUpdateRequest.getTotalAmount() == null) {
            orderUpdateRequest.setTotalAmount(BigDecimal.ZERO);
        }

        Order updateOrder = new Order();
        updateOrder.setId(orderUpdateRequest.getId());
        updateOrder.setOrderNo(orderUpdateRequest.getOrderNo());
        updateOrder.setImportBatchNo(orderUpdateRequest.getImportBatchNo());
        updateOrder.setApplyMonth(orderUpdateRequest.getApplyMonth());
        updateOrder.setOutletId(orderUpdateRequest.getOutletId());
        updateOrder.setOutletName(orderUpdateRequest.getOutletName());
        updateOrder.setSourceId(orderUpdateRequest.getSourceId());
        updateOrder.setSourceName(orderUpdateRequest.getSourceName());
        updateOrder.setProductId(orderUpdateRequest.getProductId());
        updateOrder.setModelName(orderUpdateRequest.getModelName());
        updateOrder.setQuantity(orderUpdateRequest.getQuantity());
        updateOrder.setBrandName(orderUpdateRequest.getBrandName());
        updateOrder.setInstallTime(orderUpdateRequest.getInstallTime());
        updateOrder.setContactPerson(orderUpdateRequest.getContactPerson());
        updateOrder.setContactPhone(orderUpdateRequest.getContactPhone());
        updateOrder.setContactAddress(orderUpdateRequest.getContactAddress());
        if (orderUpdateRequest.getTotalAmount() != null) {
            updateOrder.setTotalAmount(new BigDecimal(orderUpdateRequest.getTotalAmount().toString()));
        }
        updateOrder.setMatchStatus(orderUpdateRequest.getMatchStatus());
        updateOrder.setMatchRemark(orderUpdateRequest.getMatchRemark());
        updateOrder.setReconcileStatus(orderUpdateRequest.getReconcileStatus());
        updateOrder.setFinanceId(orderUpdateRequest.getFinanceId());
        
        // 设置编辑者ID（从当前登录用户获取）
        User currentUser = userContextUtils.getCurrentUser();
        updateOrder.setEditorId(currentUser.getId());
        
        updateOrder.setEditTime(new Date());
        updateOrder.setUpdateTime(new Date());

        return this.updateById(updateOrder);
    }

    @Override
    public Order getOrderById(Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "主键id不能为空");
        }
        return this.getById(id);
    }

    @Override
    public List<Order> getOrderList(OrderQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderQueryRequest();
        }

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        String orderNo = queryRequest.getOrderNo();
        String importBatchNo = queryRequest.getImportBatchNo();
        String applyMonth = queryRequest.getApplyMonth();
        Long outletId = queryRequest.getOutletId();
        Long sourceId = queryRequest.getSourceId();
        Long productId = queryRequest.getProductId();
        String brandName = queryRequest.getBrandName();
        String contactPerson = queryRequest.getContactPerson();
        String matchStatus = queryRequest.getMatchStatus();
        Integer reconcileStatus = queryRequest.getReconcileStatus();
        Long financeId = queryRequest.getFinanceId();
        Long creatorId = queryRequest.getCreatorId();
        Long editorId = queryRequest.getEditorId();
        Date createTimeStart = queryRequest.getCreateTimeStart();
        Date createTimeEnd = queryRequest.getCreateTimeEnd();
        Date installTimeStart = queryRequest.getInstallTimeStart();
        Date installTimeEnd = queryRequest.getInstallTimeEnd();

        if (orderNo != null && !orderNo.trim().isEmpty()) {
            queryWrapper.eq("orderNo", orderNo);
        }
        if (importBatchNo != null && !importBatchNo.trim().isEmpty()) {
            queryWrapper.eq("importBatchNo", importBatchNo);
        }
        if (applyMonth != null && !applyMonth.trim().isEmpty()) {
            queryWrapper.eq("applyMonth", applyMonth);
        }
        if (outletId != null) {
            queryWrapper.eq("outletId", outletId);
        }
        if (sourceId != null) {
            queryWrapper.eq("sourceId", sourceId);
        }
        if (productId != null) {
            queryWrapper.eq("productId", productId);
        }
        if (brandName != null && !brandName.trim().isEmpty()) {
            queryWrapper.eq("brandName", brandName);
        }
        if (contactPerson != null && !contactPerson.trim().isEmpty()) {
            queryWrapper.eq("contactPerson", contactPerson);
        }
        if (matchStatus != null && !matchStatus.trim().isEmpty()) {
            queryWrapper.eq("matchStatus", matchStatus);
        }
        if (reconcileStatus != null) {
            queryWrapper.eq("reconcileStatus", reconcileStatus);
        }
        if (financeId != null) {
            queryWrapper.eq("financeId", financeId);
        }
        if (creatorId != null) {
            queryWrapper.eq("creatorId", creatorId);
        }
        if (editorId != null) {
            queryWrapper.eq("editorId", editorId);
        }
        if (createTimeStart != null) {
            queryWrapper.ge("createTime", createTimeStart);
        }
        if (createTimeEnd != null) {
            queryWrapper.le("createTime", createTimeEnd);
        }
        if (installTimeStart != null) {
            queryWrapper.ge("installTime", installTimeStart);
        }
        if (installTimeEnd != null) {
            queryWrapper.le("installTime", installTimeEnd);
        }

        queryWrapper.orderByDesc("createTime");
        return this.list(queryWrapper);
    }

    @Override
    public Page<OrderVO> getOrderPage(OrderQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderQueryRequest();
        }

        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();

        Page<OrderVO> page = new Page<>(current, pageSize);
        return this.baseMapper.selectOrderVOPage(page, queryRequest);
    }

    @Override
    public List<OrderVO> getOrderVOList(List<Order> orderList) {
        if (orderList == null || orderList.isEmpty()) {
            return new ArrayList<>();
        }

        // 收集用户ID
        Set<Long> userIds = new HashSet<>();
        orderList.forEach(order -> {
            if (order.getCreatorId() != null) userIds.add(order.getCreatorId());
            if (order.getEditorId() != null) userIds.add(order.getEditorId());
            if (order.getFinanceId() != null) userIds.add(order.getFinanceId());
        });

        // 批量查询用户信息
        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            QueryWrapper<User> userQuery = new QueryWrapper<>();
            userQuery.in("id", userIds);
            userQuery.eq("isDelete", 0);
            List<User> users = userMapper.selectList(userQuery);
            userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, user -> user));
        }

        // 转换VO
        final Map<Long, User> finalUserMap = userMap;
        return orderList.stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);

            // 设置创建者姓名
            User creator = finalUserMap.get(order.getCreatorId());
            if (creator != null) {
                vo.setCreatorName(creator.getUserName());
            }

            // 设置编辑者姓名
            User editor = finalUserMap.get(order.getEditorId());
            if (editor != null) {
                vo.setEditorName(editor.getUserName());
            }

            // 设置财务人员姓名
            User finance = finalUserMap.get(order.getFinanceId());
            if (finance != null) {
                vo.setFinanceName(finance.getUserName());
            }

            // 设置计价匹配状态文本
            MatchStatusEnum matchStatusEnum = MatchStatusEnum.getByCode(order.getMatchStatus());
            if (matchStatusEnum != null) {
                vo.setMatchStatusText(matchStatusEnum.getDescription());
            }

            // 设置核对状态文本
            ReconcileStatusEnum reconcileStatusEnum = ReconcileStatusEnum.getByCode(order.getReconcileStatus());
            if (reconcileStatusEnum != null) {
                vo.setReconcileStatusText(reconcileStatusEnum.getDescription());
            }

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reconcileOrder(Long orderId) {
        if (orderId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单id不能为空");
        }

        Order order = this.getById(orderId);
        if (order == null || order.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }

        // 更新核对状态为已核对
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setReconcileStatus(ReconcileStatusEnum.CONFIRMED.getCode());
        updateOrder.setEditTime(new Date());
        updateOrder.setUpdateTime(new Date());

        return this.updateById(updateOrder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderImportResultDTO importOrders(OrderImportRequest importRequest) {
        if (importRequest == null || importRequest.getFileBase64() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "导入文件不能为空");
        }

        // 生成导入批次号
        String importBatchNo = "IMP" + DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN) + 
                              String.format("%03d", IdUtil.getSnowflakeNextId() % 1000);
        
        List<OrderImportErrorDTO> errorList = new ArrayList<>();
        List<Order> successOrders = new ArrayList<>();
        
        try {
            // 解码base64文件
            byte[] fileBytes = Base64.getDecoder().decode(importRequest.getFileBase64());
            ByteArrayInputStream inputStream = new ByteArrayInputStream(fileBytes);
            
            // 读取Excel数据
            List<OrderExcelDTO> excelDataList = EasyExcel.read(inputStream)
                    .head(OrderExcelDTO.class)
                    .sheet()
                    .doReadSync();
            
            // 处理每一行数据
            for (int i = 0; i < excelDataList.size(); i++) {
                OrderExcelDTO excelDTO = excelDataList.get(i);
                int rowNum = i + 2; // Excel行号（从2开始，第1行是标题）
                
                try {
                    // 校验网点
                    QueryWrapper<Outlet> outletQuery = new QueryWrapper<>();
                    outletQuery.eq("outletName", excelDTO.getOutletName());
                    outletQuery.eq("isDelete", 0);
                    outletQuery.eq("status", 1);
                    Outlet outlet = outletMapper.selectOne(outletQuery);
                    if (outlet == null) {
                        errorList.add(new OrderImportErrorDTO(rowNum, "网点不存在或已停用"));
                        continue;
                    }
                    
                    // 校验订单来源
                    QueryWrapper<OrderSource> sourceQuery = new QueryWrapper<>();
                    sourceQuery.eq("sourceName", excelDTO.getSourceName());
                    sourceQuery.eq("isDelete", 0);
                    sourceQuery.eq("status", 1);
                    OrderSource orderSource = orderSourceMapper.selectOne(sourceQuery);
                    if (orderSource == null) {
                        errorList.add(new OrderImportErrorDTO(rowNum, "订单来源不存在或已禁用"));
                        continue;
                    }
                    
                    // 校验订单流水号
                    if (excelDTO.getOrderNo() == null || excelDTO.getOrderNo().trim().isEmpty()) {
                        errorList.add(new OrderImportErrorDTO(rowNum, "订单流水号不能为空"));
                        continue;
                    }
                    
                    // 校验订单流水号唯一性
                    QueryWrapper<Order> orderQuery = new QueryWrapper<>();
                    orderQuery.eq("orderNo", excelDTO.getOrderNo());
                    orderQuery.eq("isDelete", 0);
                    long count = this.count(orderQuery);
                    if (count > 0) {
                        errorList.add(new OrderImportErrorDTO(rowNum, "订单流水号已存在"));
                        continue;
                    }
                    
                    // 校验总金额
                    if (excelDTO.getTotalAmount() == null || excelDTO.getTotalAmount() <= 0) {
                        errorList.add(new OrderImportErrorDTO(rowNum, "订单金额必须大于0"));
                        continue;
                    }
                    
                    // 创建订单
                    Order order = new Order();
                    order.setOrderNo(excelDTO.getOrderNo());
                    order.setImportBatchNo(importBatchNo);
                    order.setApplyMonth(excelDTO.getApplyMonth());
                    order.setOutletId(outlet.getId());
                    order.setOutletName(outlet.getOutletName());
                    order.setSourceId(orderSource.getId());
                    order.setSourceName(orderSource.getSourceName());
                    order.setModelName(excelDTO.getModelName());
                    order.setBrandName(excelDTO.getBrandName());
                    order.setInstallTime(excelDTO.getInstallTime());
                    order.setContactPerson(excelDTO.getContactPerson());
                    order.setContactPhone(excelDTO.getContactPhone());
                    order.setContactAddress(excelDTO.getContactAddress());
                    order.setQuantity(excelDTO.getQuantity() == null ? 1 : excelDTO.getQuantity());
                    order.setTotalAmount(new BigDecimal(excelDTO.getTotalAmount().toString()));
                    order.setMatchStatus(MatchStatusEnum.UNMATCHED.getCode());
                    order.setReconcileStatus(ReconcileStatusEnum.UNCHECKED.getCode());
                    User currentUser = userContextUtils.getCurrentUser();
                    order.setCreatorId(currentUser.getId());
                    order.setEditTime(new Date());
                    order.setCreateTime(new Date());
                    order.setUpdateTime(new Date());
                    order.setIsDelete(0);
                    
                    successOrders.add(order);
                    
                } catch (Exception e) {
                    errorList.add(new OrderImportErrorDTO(rowNum, "数据处理异常: " + e.getMessage()));
                    log.error("Excel导入第{}行异常", rowNum, e);
                }
            }
            
            // 批量保存成功订单
            if (!successOrders.isEmpty()) {
                this.saveBatch(successOrders);
            }
            
        } catch (Exception e) {
            log.error("Excel导入异常", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "Excel导入失败: " + e.getMessage());
        }
        
        // 构建返回结果
        OrderImportResultDTO result = new OrderImportResultDTO();
        result.setImportBatchNo(importBatchNo);
        result.setSuccessCount(successOrders.size());
        result.setFailCount(errorList.size());
        result.setErrorList(errorList);
        
        return result;
    }

    @Override
    public QueryWrapper<Order> getQueryWrapper(OrderQueryRequest queryRequest) {
        if (queryRequest == null) {
            return new QueryWrapper<>();
        }

        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        String orderNo = queryRequest.getOrderNo();
        String importBatchNo = queryRequest.getImportBatchNo();
        String applyMonth = queryRequest.getApplyMonth();
        Long outletId = queryRequest.getOutletId();
        Long sourceId = queryRequest.getSourceId();
        Long productId = queryRequest.getProductId();
        String brandName = queryRequest.getBrandName();
        String contactPerson = queryRequest.getContactPerson();
        String matchStatus = queryRequest.getMatchStatus();
        Integer reconcileStatus = queryRequest.getReconcileStatus();
        Long financeId = queryRequest.getFinanceId();
        Long creatorId = queryRequest.getCreatorId();
        Date createTimeStart = queryRequest.getCreateTimeStart();
        Date createTimeEnd = queryRequest.getCreateTimeEnd();
        Date installTimeStart = queryRequest.getInstallTimeStart();
        Date installTimeEnd = queryRequest.getInstallTimeEnd();

        if (orderNo != null && !orderNo.trim().isEmpty()) {
            queryWrapper.eq("orderNo", orderNo);
        }
        if (importBatchNo != null && !importBatchNo.trim().isEmpty()) {
            queryWrapper.eq("importBatchNo", importBatchNo);
        }
        if (applyMonth != null && !applyMonth.trim().isEmpty()) {
            queryWrapper.eq("applyMonth", applyMonth);
        }
        if (outletId != null) {
            queryWrapper.eq("outletId", outletId);
        }
        if (sourceId != null) {
            queryWrapper.eq("sourceId", sourceId);
        }
        if (productId != null) {
            queryWrapper.eq("productId", productId);
        }
        if (brandName != null && !brandName.trim().isEmpty()) {
            queryWrapper.eq("brandName", brandName);
        }
        if (contactPerson != null && !contactPerson.trim().isEmpty()) {
            queryWrapper.eq("contactPerson", contactPerson);
        }
        if (matchStatus != null && !matchStatus.trim().isEmpty()) {
            queryWrapper.eq("matchStatus", matchStatus);
        }
        if (reconcileStatus != null) {
            queryWrapper.eq("reconcileStatus", reconcileStatus);
        }
        if (financeId != null) {
            queryWrapper.eq("financeId", financeId);
        }
        if (creatorId != null) {
            queryWrapper.eq("creatorId", creatorId);
        }
        if (createTimeStart != null) {
            queryWrapper.ge("createTime", createTimeStart);
        }
        if (createTimeEnd != null) {
            queryWrapper.le("createTime", createTimeEnd);
        }
        if (installTimeStart != null) {
            queryWrapper.ge("installTime", installTimeStart);
        }
        if (installTimeEnd != null) {
            queryWrapper.le("installTime", installTimeEnd);
        }

        queryWrapper.orderByDesc("createTime");
        return queryWrapper;
    }

    @Override
    public Page<OrderVO> getOrderVOPage(OrderQueryRequest queryRequest) {
        if (queryRequest == null) {
            queryRequest = new OrderQueryRequest();
        }
        
        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();
        
        // 使用自定义分页查询
        Page<OrderVO> page = new Page<>(current, pageSize);
        return this.baseMapper.selectOrderVOPage(page, queryRequest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean executeMatch(OrderMatchRequest matchRequest) {
        if (matchRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "匹配请求不能为空");
        }

        List<Long> orderIds = matchRequest.getOrderIds();
        String importBatchNo = matchRequest.getImportBatchNo();
        String billMonth = matchRequest.getBillMonth();

        // 查询待匹配的订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        if (orderIds != null && !orderIds.isEmpty()) {
            queryWrapper.in("id", orderIds);
        } else if (importBatchNo != null && !importBatchNo.trim().isEmpty()) {
            queryWrapper.eq("importBatchNo", importBatchNo);
        } else if (billMonth != null && !billMonth.trim().isEmpty()) {
            queryWrapper.eq("applyMonth", billMonth);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请指定订单ID列表、导入批次号或账期月份");
        }

        List<Order> orderList = this.list(queryWrapper);
        if (orderList.isEmpty()) {
            return true;
        }

        User currentUser = userContextUtils.getCurrentUser();
        Long currentFinanceId = currentUser.getId();

        // 2. 状态分拣与并发拦截
        List<Order> pendingOrders = new ArrayList<>();
        List<Order> alreadyMatchedOrders = new ArrayList<>();
        for (Order order : orderList) {
            // 【关键拦截】：已锁定的绝对不能动
            if (MatchStatusEnum.LOCKED.getCode().equals(order.getMatchStatus())) {
                continue;
            }
            // 防冲突校验：如果该订单已被其他财务认领，跳过或抛出异常
            if (order.getFinanceId() != null && !order.getFinanceId().equals(currentFinanceId)) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "单号 " + order.getOrderNo() + " 正在被其他财务处理");
            }

            // 分拣：记录哪些是需要重算的旧单
            if (MatchStatusEnum.MATCHED.getCode().equals(order.getMatchStatus())) {
                alreadyMatchedOrders.add(order);
            }

            // 锁定处理人
            order.setFinanceId(currentFinanceId);
            pendingOrders.add(order);
        }

        if (pendingOrders.isEmpty()) {
            return true;
        }

        // ==========================================
        // 【新增阶段】：重算前的“剥离旧账”操作 (冲销)
        // ==========================================
        if (!alreadyMatchedOrders.isEmpty()) {
            peelOffOldStatements(alreadyMatchedOrders);
        }

        // 3. 提取所有需要查询的条件，准备批量寻址
        Set<String> outletMonthKeys = pendingOrders.stream()
                .map(o -> o.getOutletId() + "_" + o.getApplyMonth())
                .collect(Collectors.toSet());

        // 4. 批量查询：网点月度价格模板绑定关系
        Map<String, Long> outletTemplateMap = getOutletTemplateMapping(outletMonthKeys);

        // 5. 提取所有需要的 (模板ID + 商品ID) 去查价格字典
        Map<String, BigDecimal> priceDictionary = buildPriceDictionary(pendingOrders, outletTemplateMap);

        // 6. 在内存中执行计价匹配
        List<Order> successOrders = new ArrayList<>();
        List<Order> failOrders = new ArrayList<>();

        for (Order order : pendingOrders) {
            String outletMonthKey = order.getOutletId() + "_" + order.getApplyMonth();
            Long templateId = outletTemplateMap.get(outletMonthKey);

            if (templateId == null) {
                order.setMatchRemark("匹配失败：网点在 " + order.getApplyMonth() + " 月未绑定价格模板");
                failOrders.add(order);
                continue;
            }

            String priceKey = templateId + "_" + order.getProductId();
            BigDecimal settlementPrice = priceDictionary.get(priceKey);

            if (settlementPrice == null) {
                order.setMatchRemark("匹配失败：绑定的模板中未配置该商品型号的结算价");
                failOrders.add(order);
                continue;
            }

            // 成功：计算金额并更新状态
            BigDecimal totalAmount = settlementPrice.multiply(new BigDecimal(order.getQuantity()));
            order.setTotalAmount(totalAmount);
            order.setMatchStatus(MatchStatusEnum.MATCHED.getCode());
            order.setMatchRemark(""); // 匹配成功，清除之前的失败备注
            order.setTempAppliedPrice(settlementPrice);

            successOrders.add(order);
        }

        // 7. 批量更新订单表
        List<Order> allProcessedOrders = new ArrayList<>();
        allProcessedOrders.addAll(successOrders);
        allProcessedOrders.addAll(failOrders);
        this.updateBatchById(allProcessedOrders);

        // 8. 账单聚合与生成
        if (!successOrders.isEmpty()) {
            generateOrUpdateStatements(successOrders);
        }

        return true;
    }

    /**
     * 批量获取网点模板映射
     */
    private Map<String, Long> getOutletTemplateMapping(Set<String> outletMonthKeys) {
        if (outletMonthKeys.isEmpty()) {
            return new HashMap<>();
        }

        // 提取所有涉及的网点ID和月份，缩小查询范围
        Set<Long> outletIds = new HashSet<>();
        Set<String> applyMonths = new HashSet<>();
        for (String key : outletMonthKeys) {
            String[] split = key.split("_");
            outletIds.add(Long.valueOf(split[0]));
            applyMonths.add(split[1]);
        }

        QueryWrapper<OutletPriceMapping> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("outletId", outletIds);
        queryWrapper.in("applyMonth", applyMonths);
        List<OutletPriceMapping> mappings = outletPriceMappingMapper.selectList(queryWrapper);

        Map<String, Long> resultMap = new HashMap<>();
        for (OutletPriceMapping mapping : mappings) {
            String key = mapping.getOutletId() + "_" + mapping.getApplyMonth();
            // 只有在请求的组合中的才放入结果
            if (outletMonthKeys.contains(key)) {
                resultMap.put(key, mapping.getTemplateId());
            }
        }
        return resultMap;
    }

    /**
     * 构建价格字典
     */
    private Map<String, BigDecimal> buildPriceDictionary(List<Order> pendingOrders, Map<String, Long> outletTemplateMap) {
        Set<Long> templateIds = new HashSet<>(outletTemplateMap.values());
        if (templateIds.isEmpty()) {
            return new HashMap<>();
        }

        QueryWrapper<PriceTemplateDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("templateId", templateIds);
        List<PriceTemplateDetail> details = priceTemplateDetailMapper.selectList(queryWrapper);

        return details.stream().collect(Collectors.toMap(
                d -> d.getTemplateId() + "_" + d.getProductId(),
                PriceTemplateDetail::getSettlementPrice,
                (v1, v2) -> v1
        ));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean withdrawMatch(OrderMatchRequest withdrawRequest) {
        if (withdrawRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "撤回请求不能为空");
        }

        List<Long> orderIds = withdrawRequest.getOrderIds();
        String importBatchNo = withdrawRequest.getImportBatchNo();
        String billMonth = withdrawRequest.getBillMonth();

        // 查询订单
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        if (orderIds != null && !orderIds.isEmpty()) {
            queryWrapper.in("id", orderIds);
        } else if (importBatchNo != null && !importBatchNo.trim().isEmpty()) {
            queryWrapper.eq("importBatchNo", importBatchNo);
        } else if (billMonth != null && !billMonth.trim().isEmpty()) {
            queryWrapper.eq("applyMonth", billMonth);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请指定订单ID列表、导入批次号或账期月份");
        }

        List<Order> orderList = this.list(queryWrapper);
        if (orderList.isEmpty()) {
            return true;
        }

        User currentUser = userContextUtils.getCurrentUser();
        Long currentFinanceId = currentUser.getId();

        List<Order> alreadyMatchedOrders = new ArrayList<>();
        for (Order order : orderList) {
            // 只处理已匹配且未锁定的
            if (MatchStatusEnum.MATCHED.getCode().equals(order.getMatchStatus())) {
                // 防冲突校验
                if (order.getFinanceId() != null && !order.getFinanceId().equals(currentFinanceId)) {
                    throw new BusinessException(ErrorCode.OPERATION_ERROR, "单号 " + order.getOrderNo() + " 正在被其他财务处理");
                }
                alreadyMatchedOrders.add(order);
            }
        }

        if (alreadyMatchedOrders.isEmpty()) {
            return true;
        }

        // 剥离旧账
        peelOffOldStatements(alreadyMatchedOrders);

        // 更新订单状态
        return this.updateBatchById(alreadyMatchedOrders);
    }

    /**
     * 剥离旧账：将已匹配的订单从现有的结算单中扣除，并删除明细，恢复为未匹配状态
     */
    private void peelOffOldStatements(List<Order> alreadyMatchedOrders) {
        if (alreadyMatchedOrders == null || alreadyMatchedOrders.isEmpty()) {
            return;
        }
        List<Long> matchedOrderIds = alreadyMatchedOrders.stream()
                .map(Order::getId).collect(Collectors.toList());

        // 1. 查出这些订单对应的旧账单明细 (statementDetail)
        QueryWrapper<StatementDetail> detailQueryWrapper = new QueryWrapper<>();
        detailQueryWrapper.in("orderId", matchedOrderIds);
        detailQueryWrapper.eq("isDelete", 0);
        List<StatementDetail> oldDetails = statementDetailService.list(detailQueryWrapper);
        if (oldDetails.isEmpty()) return;

        // 2. 按主账单 ID 分组计算需要扣除的金额汇总
        Map<Long, BigDecimal> deductAmountMap = new HashMap<>();
        for (StatementDetail detail : oldDetails) {
            deductAmountMap.merge(detail.getStatementId(), detail.getSubTotal(), BigDecimal::add);
        }

        // 3. 更新主账单 (statement) 的总金额
        for (Map.Entry<Long, BigDecimal> entry : deductAmountMap.entrySet()) {
            Long statementId = entry.getKey();
            BigDecimal deductAmount = entry.getValue();

            Statement statement = statementMapper.selectById(statementId);
            if (statement != null) {
                // 总额减去这批订单的旧金额
                BigDecimal newTotal = statement.getTotalAmount().subtract(deductAmount);
                statement.setTotalAmount(newTotal.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newTotal);

                // 【关键状态降级】：如果是网点打回 (DISPUTED) 触发的重算，一旦改了金额，账单必须退回草稿 (DRAFT)
                if (StatementStatusEnum.DISPUTED.getCode().equals(statement.getStatementStatus())) {
                    statement.setStatementStatus(StatementStatusEnum.DRAFT.getCode());
                    statement.setDisputeReason("");
                }
                statement.setUpdateTime(new Date());
                statementMapper.updateById(statement);
            }
        }

        // 4. 物理/逻辑删除这批旧的对账单明细
        List<Long> detailIdsToDelete = oldDetails.stream().map(StatementDetail::getId).collect(Collectors.toList());
        statementDetailService.removeByIds(detailIdsToDelete);

        // 5. 将这批订单在内存中洗成 UNMATCHED，抹平旧金额，以便后续无缝走新单逻辑
        for (Order order : alreadyMatchedOrders) {
            order.setMatchStatus(MatchStatusEnum.UNMATCHED.getCode());
            order.setTotalAmount(BigDecimal.ZERO);
            order.setTempAppliedPrice(null);
        }
    }

    /**
     * 账单聚合与生成
     */
    private void generateOrUpdateStatements(List<Order> successOrders) {
        // 1. 按 "网点ID + 账期月份" 分组
        Map<String, List<Order>> groupedOrders = successOrders.stream()
                .collect(Collectors.groupingBy(o -> o.getOutletId() + "_" + o.getApplyMonth()));

        List<StatementDetail> allNewDetails = new ArrayList<>();

        for (Map.Entry<String, List<Order>> entry : groupedOrders.entrySet()) {
            String groupKey = entry.getKey();
            String[] split = groupKey.split("_");
            Long currentOutletId = Long.valueOf(split[0]);
            String currentMonth = split[1];
            List<Order> ordersInGroup = entry.getValue();

            BigDecimal currentBatchTotalAmount = ordersInGroup.stream()
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 3. 查询该网点该月是否已有账单
            QueryWrapper<Statement> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("outletId", currentOutletId);
            queryWrapper.eq("billMonth", currentMonth);
            queryWrapper.eq("isDelete", 0);
            Statement existingStatement = statementMapper.selectOne(queryWrapper);

            Long targetStatementId;

            if (existingStatement == null) {
                Statement newStatement = new Statement();
                newStatement.setStatementNo("ZD" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + IdUtil.getSnowflakeNextId() % 1000);
                newStatement.setOutletId(currentOutletId);
                newStatement.setBillMonth(currentMonth);
                newStatement.setTotalAmount(currentBatchTotalAmount);
                newStatement.setStatementStatus(StatementStatusEnum.DRAFT.getCode());
                newStatement.setCreateTime(new Date());
                newStatement.setUpdateTime(new Date());

                statementMapper.insert(newStatement);
                targetStatementId = newStatement.getId();
            } else {
                // 检查状态
                String status = existingStatement.getStatementStatus();
                if (StatementStatusEnum.PENDING_OUTLET.getCode().equals(status) ||
                        StatementStatusEnum.COMPLETED.getCode().equals(status)) {
                    throw new BusinessException(ErrorCode.OPERATION_ERROR, "网点 " + currentOutletId + " 在 " + currentMonth + " 的账单已锁定，无法追加计价订单");
                }

                existingStatement.setTotalAmount(existingStatement.getTotalAmount().add(currentBatchTotalAmount));
                existingStatement.setStatementStatus(StatementStatusEnum.DRAFT.getCode());
                existingStatement.setUpdateTime(new Date());

                statementMapper.updateById(existingStatement);
                targetStatementId = existingStatement.getId();
            }

            // 4. 转化为账单明细
            for (Order order : ordersInGroup) {
                StatementDetail detail = new StatementDetail();
                detail.setStatementId(targetStatementId);
                detail.setOrderId(order.getId());
                detail.setProductId(order.getProductId());
                detail.setQuantity(order.getQuantity());
                detail.setAppliedPrice(order.getTempAppliedPrice());
                detail.setSubTotal(order.getTotalAmount());
                detail.setCreateTime(new Date());
                detail.setUpdateTime(new Date());

                allNewDetails.add(detail);
            }
        }

        if (!allNewDetails.isEmpty()) {
            statementDetailService.saveBatch(allNewDetails);
        }
    }
}
