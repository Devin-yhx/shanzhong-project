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
import com.shanzhong.shanzhongprojectback.model.dto.brand.BrandAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.brand.BrandQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.brand.BrandUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Brand;
import com.shanzhong.shanzhongprojectback.model.vo.BrandVO;
import com.shanzhong.shanzhongprojectback.service.BrandService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/brand")
public class BrandController {

    @Resource
    private BrandService brandService;

    /**
     * 新增品牌
     */
    @PostMapping("/add")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Long> addBrand(@RequestBody BrandAddRequest brandAddRequest) {
        ThrowUtils.throwIf(brandAddRequest == null, ErrorCode.PARAMS_ERROR);
        String brandName = brandAddRequest.getBrandName();
        ThrowUtils.throwIf(brandName == null || brandName.trim().isEmpty(), ErrorCode.PARAMS_ERROR, "品牌名称不能为空");

        Long brandId = brandService.addBrand(brandName);
        return ResultUtils.success(brandId);
    }

    /**
     * 修改品牌
     */
    @PostMapping("/update")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> updateBrand(@RequestBody BrandUpdateRequest brandUpdateRequest) {
        if (brandUpdateRequest == null || brandUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long brandId = brandUpdateRequest.getId();
        String newBrandName = brandUpdateRequest.getBrandName();
        ThrowUtils.throwIf(newBrandName == null || newBrandName.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "品牌名称不能为空");

        boolean result = brandService.updateBrand(brandId, newBrandName);
        return ResultUtils.success(result);
    }

    /**
     * 删除品牌
     */
    @PostMapping("/delete")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> deleteBrand(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = brandService.deleteBrand(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 分页获取品牌列表（仅管理员）
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<BrandVO>> listBrandByPage(@RequestBody BrandQueryRequest brandQueryRequest) {
        ThrowUtils.throwIf(brandQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = brandQueryRequest.getCurrent();
        long pageSize = brandQueryRequest.getPageSize();
        Page<Brand> brandPage = brandService.page(new Page<>(current, pageSize),
                brandService.getQueryWrapper(brandQueryRequest));
        Page<BrandVO> brandVOPage = new Page<>(current, pageSize, brandPage.getTotal());
        List<BrandVO> brandVOList = brandService.getBrandVOList(brandPage.getRecords());
        brandVOPage.setRecords(brandVOList);
        return ResultUtils.success(brandVOPage);
    }

    /**
     * 启用品牌
     */
    @PostMapping("/enable")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> enableBrand(@RequestBody Long brandId) {
        if (brandId == null || brandId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = brandService.updateStatus(brandId, 1);
        return ResultUtils.success(result);
    }

    /**
     * 禁用品牌
     */
    @PostMapping("/disable")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> disableBrand(@RequestBody Long brandId) {
        if (brandId == null || brandId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = brandService.updateStatus(brandId, 0);
        return ResultUtils.success(result);
    }
}
