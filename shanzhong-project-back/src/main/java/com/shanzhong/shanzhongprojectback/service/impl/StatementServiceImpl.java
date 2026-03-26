package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.OutletMapper;
import com.shanzhong.shanzhongprojectback.mapper.ProductMapper;
import com.shanzhong.shanzhongprojectback.mapper.StatementDetailMapper;
import com.shanzhong.shanzhongprojectback.mapper.StatementMapper;
import com.shanzhong.shanzhongprojectback.model.dto.statement.StatementQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.*;
import com.shanzhong.shanzhongprojectback.model.entity.Order;
import com.shanzhong.shanzhongprojectback.model.enums.MatchStatusEnum;
import com.shanzhong.shanzhongprojectback.model.enums.ReconcileStatusEnum;
import com.shanzhong.shanzhongprojectback.model.enums.StatementStatusEnum;
import com.shanzhong.shanzhongprojectback.model.vo.StatementDetailVO;
import com.shanzhong.shanzhongprojectback.model.vo.StatementVO;
import com.shanzhong.shanzhongprojectback.service.OrderService;
import com.shanzhong.shanzhongprojectback.service.StatementService;
import com.shanzhong.shanzhongprojectback.utils.UserContextUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【statement(Statement表)】的数据库操作Service实现
* @createDate 2026-03-05 19:00:00
*/
@Service
public class StatementServiceImpl extends ServiceImpl<StatementMapper, Statement>
    implements StatementService {

    @Resource
    private OutletMapper outletMapper;

    @Resource
    private StatementDetailMapper statementDetailMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private OrderService orderService;

    @Resource
    private UserContextUtils userContextUtils;

    @Override
    public QueryWrapper<Statement> getQueryWrapper(StatementQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }

        QueryWrapper<Statement> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        // 账期月份查询
        if (queryRequest.getBillMonth() != null && !queryRequest.getBillMonth().trim().isEmpty()) {
            queryWrapper.eq("billMonth", queryRequest.getBillMonth());
        }

        // 网点ID查询 - 根据用户角色处理
        Long outletId = queryRequest.getOutletId();
        String userRole = userContextUtils.getCurrentUserRole();
        
        // 如果当前用户是网点角色，强制使用当前用户的网点ID
        if (UserConstant.OUTLET_ROLE.equals(userRole)) {
            Long currentUserOutletId = userContextUtils.getCurrentUserOutletId();
            if (currentUserOutletId != null) {
                queryWrapper.eq("outletId", currentUserOutletId);
            }
        } else if (outletId != null && outletId > 0) {
            // 财务或管理员可以指定网点ID查询
            queryWrapper.eq("outletId", outletId);
        }
        // 如果财务/管理员没有指定outletId，则不添加outletId条件，查询所有

        // 状态查询
        if (queryRequest.getStatementStatus() != null && !queryRequest.getStatementStatus().trim().isEmpty()) {
            queryWrapper.eq("statementStatus", queryRequest.getStatementStatus());
        }

        // 按创建时间倒序排列
        queryWrapper.orderByDesc("createTime");

        return queryWrapper;
    }

    @Override
    public Page<StatementVO> getStatementVOPage(StatementQueryRequest queryRequest) {
        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();
        
        if (current <= 0 || pageSize <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "分页参数错误");
        }

        QueryWrapper<Statement> queryWrapper = getQueryWrapper(queryRequest);
        Page<Statement> statementPage = page(new Page<>(current, pageSize), queryWrapper);
        
        return convertToStatementVOPage(statementPage);
    }

    @Override
    public List<StatementVO> getStatementVOList(List<Statement> statementList) {
        if (statementList == null || statementList.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取所有网点ID
        List<Long> outletIds = statementList.stream()
                .map(Statement::getOutletId)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询网点信息
        Map<Long, String> outletNameMap = outletMapper.selectBatchIds(outletIds).stream()
                .collect(Collectors.toMap(Outlet::getId, Outlet::getOutletName));

        // 转换为VO列表
        return statementList.stream()
                .map(statement -> {
                    StatementVO statementVO = new StatementVO();
                    BeanUtils.copyProperties(statement, statementVO);
                    
                    // 设置网点名称
                    statementVO.setOutletName(outletNameMap.get(statement.getOutletId()));
                    
                    // 设置状态中文显示
                    statementVO.setStatementStatusText(getStatusText(statement.getStatementStatus()));
                    
                    return statementVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    public StatementVO getStatementVO(Statement statement) {
        if (statement == null) {
            return null;
        }

        StatementVO statementVO = new StatementVO();
        BeanUtils.copyProperties(statement, statementVO);

        // 查询网点名称
        Outlet outlet = outletMapper.selectById(statement.getOutletId());
        if (outlet != null) {
            statementVO.setOutletName(outlet.getOutletName());
        }

        // 设置状态中文显示
        statementVO.setStatementStatusText(getStatusText(statement.getStatementStatus()));

        return statementVO;
    }

    @Override
    public List<StatementDetailVO> getStatementDetailList(Long statementId) {
        if (statementId == null || statementId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单ID不能为空");
        }

        // 查询结算单明细
        QueryWrapper<StatementDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("statementId", statementId);
        queryWrapper.eq("isDelete", 0);
        List<StatementDetail> detailList = statementDetailMapper.selectList(queryWrapper);

        if (detailList.isEmpty()) {
            return new ArrayList<>();
        }

        // 提取 productId 并去查 product 表获取真实品牌和型号
        Set<Long> productIds = detailList.stream()
                .map(StatementDetail::getProductId)
                .collect(Collectors.toSet());

        Map<Long, Product> productMap = new HashMap<>();
        if (!productIds.isEmpty()) {
            QueryWrapper<Product> productQuery = new QueryWrapper<>();
            productQuery.in("id", productIds);
            productQuery.eq("isDelete", 0);
            List<Product> products = productMapper.selectList(productQuery);
            productMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));
        }

        // 转换为VO列表
        final Map<Long, Product> finalProductMap = productMap;
        return detailList.stream()
                .map(detail -> {
                    StatementDetailVO detailVO = new StatementDetailVO();
                    BeanUtils.copyProperties(detail, detailVO);
                    // 关联查询商品信息（品牌名称、型号名称）
                    Product product = finalProductMap.get(detail.getProductId());
                    if (product != null) {
                        detailVO.setBrandName(product.getBrandName());
                        detailVO.setModelName(product.getModelName());
                    } else {
                        detailVO.setBrandName("-");
                        detailVO.setModelName("商品已删除/未知");
                    }
                    return detailVO;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean financeSend(Long statementId) {
        if (statementId == null || statementId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单ID不能为空");
        }

        Statement statement = getById(statementId);
        if (statement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算单不存在");
        }

        // 校验状态必须为 DRAFT
        if (!StatementStatusEnum.DRAFT.getCode().equals(statement.getStatementStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                "只有待财务确认状态的结算单才能发送");
        }

        // 更新状态为 PENDING_OUTLET
        statement.setStatementStatus(StatementStatusEnum.PENDING_OUTLET.getCode());
        return updateById(statement);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outletConfirm(Long statementId) {
        if (statementId == null || statementId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单ID不能为空");
        }

        Statement statement = getById(statementId);
        if (statement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算单不存在");
        }

        // 校验状态必须为 PENDING_OUTLET
        if (!StatementStatusEnum.PENDING_OUTLET.getCode().equals(statement.getStatementStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                "只有待网点确认状态的结算单才能确认");
        }

        // 校验当前用户是否有权限操作该网点的结算单
        String userRole = userContextUtils.getCurrentUserRole();
        if (UserConstant.OUTLET_ROLE.equals(userRole)) {
            Long currentUserOutletId = userContextUtils.getCurrentUserOutletId();
            if (currentUserOutletId == null || !currentUserOutletId.equals(statement.getOutletId())) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权操作其他网点的结算单");
            }
        }

        // 1. 更新状态为 COMPLETED
        statement.setStatementStatus(StatementStatusEnum.COMPLETED.getCode());
        boolean updated = updateById(statement);

        // 2. 【核心修复】：底层订单永久封板
        QueryWrapper<StatementDetail> detailQuery = new QueryWrapper<>();
        detailQuery.eq("statementId", statementId);
        detailQuery.eq("isDelete", 0);
        List<StatementDetail> details = statementDetailMapper.selectList(detailQuery);

        if (!details.isEmpty()) {
            List<Long> orderIds = details.stream()
                    .map(StatementDetail::getOrderId)
                    .collect(Collectors.toList());

            Order updateOrder = new Order();
            // 设置计价状态为“已锁定”，核对状态为“已核对无误”
            updateOrder.setMatchStatus(MatchStatusEnum.LOCKED.getCode());
            updateOrder.setReconcileStatus(ReconcileStatusEnum.CONFIRMED.getCode());

            QueryWrapper<Order> orderUpdateWrapper = new QueryWrapper<>();
            orderUpdateWrapper.in("id", orderIds);
            orderService.update(updateOrder, orderUpdateWrapper);
        }

        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean financeWithdraw(Long statementId) {
        if (statementId == null || statementId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单ID不能为空");
        }

        Statement statement = getById(statementId);
        if (statement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算单不存在");
        }

        // 只能撤回还没被网点处理的单子
        if (!StatementStatusEnum.PENDING_OUTLET.getCode().equals(statement.getStatementStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "只能撤回待网点确认状态的结算单");
        }

        // 状态退回草稿，让财务可以重新去订单页改单
        statement.setStatementStatus(StatementStatusEnum.DRAFT.getCode());
        return updateById(statement);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean outletDispute(Long statementId, String disputeReason) {
        if (statementId == null || statementId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "结算单ID不能为空");
        }
        if (disputeReason == null || disputeReason.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "驳回原因不能为空");
        }

        Statement statement = getById(statementId);
        if (statement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算单不存在");
        }

        // 校验状态必须为 PENDING_OUTLET
        if (!StatementStatusEnum.PENDING_OUTLET.getCode().equals(statement.getStatementStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                "只有待网点确认状态的结算单才能发起异议");
        }

        // 校验当前用户是否有权限操作该网点的结算单
        String userRole = userContextUtils.getCurrentUserRole();
        if (UserConstant.OUTLET_ROLE.equals(userRole)) {
            Long currentUserOutletId = userContextUtils.getCurrentUserOutletId();
            if (currentUserOutletId == null || !currentUserOutletId.equals(statement.getOutletId())) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权操作其他网点的结算单");
            }
        }

        // 更新状态为 DISPUTED，并记录驳回原因
        statement.setStatementStatus(StatementStatusEnum.DISPUTED.getCode());
        statement.setDisputeReason(disputeReason);
        return updateById(statement);
    }

    /**
     * 将Statement分页转换为StatementVO分页
     */
    private Page<StatementVO> convertToStatementVOPage(Page<Statement> statementPage) {
        Page<StatementVO> statementVOPage = new Page<>();
        BeanUtils.copyProperties(statementPage, statementVOPage, "records");

        List<StatementVO> statementVOList = getStatementVOList(statementPage.getRecords());
        statementVOPage.setRecords(statementVOList);

        return statementVOPage;
    }

    /**
     * 获取状态中文显示
     */
    private String getStatusText(String status) {
        StatementStatusEnum statusEnum = StatementStatusEnum.getByCode(status);
        return statusEnum != null ? statusEnum.getDescription() : "未知";
    }
}
