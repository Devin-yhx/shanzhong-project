package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplate.PriceTemplateAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplate.PriceTemplateQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplate.PriceTemplateUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplate;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateVO;
import com.shanzhong.shanzhongprojectback.service.PriceTemplateService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/price-template")
public class PriceTemplateController {

    @Resource
    private PriceTemplateService priceTemplateService;

    /**
     * 新增模板
     */
    @PostMapping("/add")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Long> addPriceTemplate(@RequestBody PriceTemplateAddRequest priceTemplateAddRequest) {
        ThrowUtils.throwIf(priceTemplateAddRequest == null, ErrorCode.PARAMS_ERROR);
        String templateName = priceTemplateAddRequest.getTemplateName();
        ThrowUtils.throwIf(templateName == null || templateName.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "模板名称不能为空");

        String remark = priceTemplateAddRequest.getRemark();
        String applyMonth = priceTemplateAddRequest.getApplyMonth();
        ThrowUtils.throwIf(applyMonth == null || applyMonth.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "生效月份不能为空");

        Long templateId = priceTemplateService.addPriceTemplate(templateName, remark, applyMonth);
        return ResultUtils.success(templateId);
    }

    /**
     * 修改模板
     */
    @PutMapping("/update")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> updatePriceTemplate(@RequestBody PriceTemplateUpdateRequest priceTemplateUpdateRequest) {
        if (priceTemplateUpdateRequest == null || priceTemplateUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long id = priceTemplateUpdateRequest.getId();
        String templateName = priceTemplateUpdateRequest.getTemplateName();
        ThrowUtils.throwIf(templateName == null || templateName.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "模板名称不能为空");

        String remark = priceTemplateUpdateRequest.getRemark();
        String applyMonth = priceTemplateUpdateRequest.getApplyMonth();
        ThrowUtils.throwIf(applyMonth == null || applyMonth.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "生效月份不能为空");

        boolean result = priceTemplateService.updatePriceTemplate(id, templateName, remark, applyMonth);
        return ResultUtils.success(result);
    }

    /**
     * 删除模板
     */
    @DeleteMapping("/delete/{id}")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> deletePriceTemplate(@PathVariable Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = priceTemplateService.deletePriceTemplate(id);
        return ResultUtils.success(result);
    }

    /**
     * 分页查询模板列表
     */
    @GetMapping("/page")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<PriceTemplateVO>> listPriceTemplateByPage(PriceTemplateQueryRequest priceTemplateQueryRequest) {
        ThrowUtils.throwIf(priceTemplateQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = priceTemplateQueryRequest.getCurrent();
        long pageSize = priceTemplateQueryRequest.getPageSize();
        Page<PriceTemplate> priceTemplatePage = priceTemplateService.page(new Page<>(current, pageSize),
                priceTemplateService.getQueryWrapper(priceTemplateQueryRequest));
        Page<PriceTemplateVO> priceTemplateVOPage = new Page<>(current, pageSize, priceTemplatePage.getTotal());
        List<PriceTemplateVO> priceTemplateVOList = priceTemplateService.getPriceTemplateVOList(priceTemplatePage.getRecords());
        priceTemplateVOPage.setRecords(priceTemplateVOList);
        return ResultUtils.success(priceTemplateVOPage);
    }
}