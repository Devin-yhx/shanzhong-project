package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.outletmapping.OutletMappingBindRequest;
import com.shanzhong.shanzhongprojectback.model.dto.outletmapping.OutletMappingQueryRequest;
import com.shanzhong.shanzhongprojectback.model.vo.OutletMappingVO;
import com.shanzhong.shanzhongprojectback.service.OutletPriceMappingService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 网点授权配置管理控制器
 */
@RestController
@RequestMapping("/outlet-mapping")
public class OutletMappingController {

    @Resource
    private OutletPriceMappingService outletPriceMappingService;

    /**
     * 网点绑价列表分页查询
     */
    @PostMapping("/page")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<OutletMappingVO>> getOutletMappingPage(@RequestBody OutletMappingQueryRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        long current = request.getCurrent();
        long pageSize = request.getPageSize();
        ThrowUtils.throwIf(current <= 0 || pageSize <= 0, ErrorCode.PARAMS_ERROR, "分页参数错误");
        
        Page<OutletMappingVO> page = outletPriceMappingService.getOutletMappingPage(request);
        return ResultUtils.success(page);
    }

    /**
     * 为网点绑定/修改模板
     */
    @PostMapping("/bind")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> bindOutletTemplate(@RequestBody OutletMappingBindRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long outletId = request.getOutletId();
        Long templateId = request.getTemplateId();
        String applyMonth = request.getApplyMonth();
        
        ThrowUtils.throwIf(outletId == null || outletId <= 0, 
            ErrorCode.PARAMS_ERROR, "网点ID不能为空");
        ThrowUtils.throwIf(templateId == null || templateId <= 0, 
            ErrorCode.PARAMS_ERROR, "模板ID不能为空");
        ThrowUtils.throwIf(applyMonth == null || applyMonth.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "生效月份不能为空");
        
        boolean result = outletPriceMappingService.bindOutletTemplate(outletId, templateId, applyMonth);
        return ResultUtils.success(result);
    }

    /**
     * 解绑网点的模板
     */
    @DeleteMapping("/unbind")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> unbindOutletTemplate(@RequestBody OutletMappingBindRequest request) {
        if (request == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long outletId = request.getOutletId();
        String applyMonth = request.getApplyMonth();
        
        ThrowUtils.throwIf(outletId == null || outletId <= 0, 
            ErrorCode.PARAMS_ERROR, "网点ID不能为空");
        ThrowUtils.throwIf(applyMonth == null || applyMonth.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "生效月份不能为空");
        
        boolean result = outletPriceMappingService.unbindOutletTemplate(outletId, applyMonth);
        return ResultUtils.success(result);
    }

    /**
     * 删除网点的价格模板绑定
     */
    @DeleteMapping("/delete/{id}")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> deleteOutletMapping(@PathVariable Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, 
            ErrorCode.PARAMS_ERROR, "ID 不能为空");
        
        boolean result = outletPriceMappingService.deleteOutletMapping(id);
        return ResultUtils.success(result);
    }
}