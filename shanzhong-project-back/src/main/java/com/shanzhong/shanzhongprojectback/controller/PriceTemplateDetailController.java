package com.shanzhong.shanzhongprojectback.controller;

import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.PriceTemplateDetailBatchSaveRequest;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.PriceTemplateDetailRemoveRequest;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateDetailVO;
import com.shanzhong.shanzhongprojectback.service.PriceTemplateDetailService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/price-template-detail")
public class PriceTemplateDetailController {

    @Resource
    private PriceTemplateDetailService priceTemplateDetailService;

    /**
     * 获取模板下属商品及价格列表
     */
    @GetMapping("/list/{templateId}")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<List<PriceTemplateDetailVO>> listPriceTemplateDetail(@PathVariable Long templateId) {
        ThrowUtils.throwIf(templateId == null || templateId <= 0, ErrorCode.PARAMS_ERROR, "模板ID不能为空");
        List<PriceTemplateDetailVO> detailList = priceTemplateDetailService.listByTemplateId(templateId);
        return ResultUtils.success(detailList);
    }

    /**
     * 批量保存/修改明细
     */
    @PostMapping("/saveBatch")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> saveBatchDetail(@RequestBody PriceTemplateDetailBatchSaveRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        Long templateId = request.getTemplateId();
        ThrowUtils.throwIf(templateId == null || templateId <= 0, ErrorCode.PARAMS_ERROR, "模板ID不能为空");
        
        if (request.getProductPriceList() == null || request.getProductPriceList().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "商品价格列表不能为空");
        }
        
        // 验证商品价格列表
        for (com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.ProductPriceDTO dto : request.getProductPriceList()) {
            ThrowUtils.throwIf(dto.getProductId() == null || dto.getProductId() <= 0, 
                ErrorCode.PARAMS_ERROR, "商品ID不能为空");
            ThrowUtils.throwIf(dto.getSettlementPrice() == null || dto.getSettlementPrice().compareTo(java.math.BigDecimal.ZERO) < 0, 
                ErrorCode.PARAMS_ERROR, "结算单价必须大于等于0");
        }
        
        boolean result = priceTemplateDetailService.saveBatchDetail(request);
        return ResultUtils.success(result);
    }

    /**
     * 移除某个商品的定价
     */
    @DeleteMapping("/remove")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> removeDetail(@RequestBody PriceTemplateDetailRemoveRequest request) {
        ThrowUtils.throwIf(request == null, ErrorCode.PARAMS_ERROR);
        Long templateId = request.getTemplateId();
        Long productId = request.getProductId();
        ThrowUtils.throwIf(templateId == null || templateId <= 0, ErrorCode.PARAMS_ERROR, "模板ID不能为空");
        ThrowUtils.throwIf(productId == null || productId <= 0, ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        
        boolean result = priceTemplateDetailService.removeDetail(request);
        return ResultUtils.success(result);
    }
}