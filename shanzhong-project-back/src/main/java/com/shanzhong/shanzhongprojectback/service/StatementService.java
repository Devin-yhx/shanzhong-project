package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.statement.StatementQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Statement;
import com.shanzhong.shanzhongprojectback.model.vo.StatementDetailVO;
import com.shanzhong.shanzhongprojectback.model.vo.StatementVO;

import java.util.List;

/**
* @author 19148
* @description 针对表【statement(Statement表)】的数据库操作Service
* @createDate 2026-03-05 19:00:00
*/
public interface StatementService extends IService<Statement> {

    /**
     * 获取查询条件包装器
     */
    QueryWrapper<Statement> getQueryWrapper(StatementQueryRequest queryRequest);

    /**
     * 分页获取结算单VO列表
     */
    Page<StatementVO> getStatementVOPage(StatementQueryRequest queryRequest);

    /**
     * 获取结算单VO列表
     */
    List<StatementVO> getStatementVOList(List<Statement> statementList);

    /**
     * 获取结算单详情VO
     */
    StatementVO getStatementVO(Statement statement);

    /**
     * 获取结算单明细列表
     */
    List<StatementDetailVO> getStatementDetailList(Long statementId);

    /**
     * 财务操作：确认发送
     */
    boolean financeSend(Long statementId);

    /**
     * 财务操作：撤回发送
     */
    boolean financeWithdraw(Long statementId);

    /**
     * 网点操作：确认无误
     */
    boolean outletConfirm(Long statementId);

    /**
     * 网点操作：发起异议
     */
    boolean outletDispute(Long statementId, String disputeReason);
}
