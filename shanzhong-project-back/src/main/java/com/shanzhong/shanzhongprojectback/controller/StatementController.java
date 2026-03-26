package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.model.dto.statement.StatementDisputeRequest;
import com.shanzhong.shanzhongprojectback.model.dto.statement.StatementQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Statement;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.model.vo.StatementDetailVO;
import com.shanzhong.shanzhongprojectback.model.vo.StatementVO;
import com.shanzhong.shanzhongprojectback.service.StatementService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 对账管理控制器
 */
@RestController
@RequestMapping("/statement")
public class StatementController {

    @Resource
    private StatementService statementService;

    /**
     * 分页获取结算单列表
     * GET /statement/page
     */
    @PostMapping("/page")
    @AuthCheck(mustRole = "")
    public BaseResponse<Page<StatementVO>> getStatementPage(@RequestBody StatementQueryRequest queryRequest) {
        if (queryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Page<StatementVO> statementVOPage = statementService.getStatementVOPage(queryRequest);
        return ResultUtils.success(statementVOPage);
    }

    /**
     * 获取结算单详情
     * GET /statement/detail/{statementId}
     */
    @GetMapping("/detail/{statementId}")
    @AuthCheck(mustRole = "")
    public BaseResponse<StatementVO> getStatementDetail(@PathVariable Long statementId) {
        // 查询结算单主信息
        Statement statement = statementService.getById(statementId);
        if (statement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "结算单不存在");
        }
        
        StatementVO statementVO = statementService.getStatementVO(statement);
        return ResultUtils.success(statementVO);
    }

    /**
     * 获取结算单明细列表
     * GET /statement/detail/list/{statementId}
     */
    @GetMapping("/detail/list/{statementId}")
    @AuthCheck(mustRole = "")
    public BaseResponse<List<StatementDetailVO>> getStatementDetailList(@PathVariable Long statementId) {
        List<StatementDetailVO> detailList = statementService.getStatementDetailList(statementId);
        return ResultUtils.success(detailList);
    }

    /**
     * 财务操作：确认发送
     * PUT /statement/finance/send/{statementId}
     */
    @PutMapping("/finance/send/{statementId}")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> financeSend(@PathVariable Long statementId) {
        boolean result = statementService.financeSend(statementId);
        return ResultUtils.success(result);
    }

    /**
     * 财务操作：撤回发送
     * PUT /statement/finance/withdraw/{statementId}
     */
    @PutMapping("/finance/withdraw/{statementId}")
    @AuthCheck(mustRole = UserConstant.FINANCE_ROLE)
    public BaseResponse<Boolean> financeWithdraw(@PathVariable Long statementId) {
        boolean result = statementService.financeWithdraw(statementId);
        return ResultUtils.success(result);
    }

    /**
     * 网点操作：确认无误
     * PUT /statement/outlet/confirm/{statementId}
     */
    @PutMapping("/outlet/confirm/{statementId}")
    @AuthCheck(mustRole = UserConstant.OUTLET_ROLE)
    public BaseResponse<Boolean> outletConfirm(@PathVariable Long statementId) {
        boolean result = statementService.outletConfirm(statementId);
        return ResultUtils.success(result);
    }

    /**
     * 网点操作：发起异议
     * PUT /statement/outlet/dispute
     */
    @PutMapping("/outlet/dispute")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> outletDispute(@RequestBody StatementDisputeRequest disputeRequest) {
        if (disputeRequest == null || disputeRequest.getStatementId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数不能为空");
        }
        boolean result = statementService.outletDispute(
            disputeRequest.getStatementId(), 
            disputeRequest.getDisputeReason()
        );
        return ResultUtils.success(result);
    }
}
