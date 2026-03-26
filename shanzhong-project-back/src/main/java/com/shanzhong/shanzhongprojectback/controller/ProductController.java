package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.DeleteRequest;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.product.ProductAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.product.ProductQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.product.ProductUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Product;
import com.shanzhong.shanzhongprojectback.model.vo.ProductVO;
import com.shanzhong.shanzhongprojectback.service.ProductService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Resource
    private ProductService productService;

    /**
     * 新增商品
     */
    @PostMapping("/add")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Long> addProduct(@RequestBody ProductAddRequest productAddRequest) {
        ThrowUtils.throwIf(productAddRequest == null, ErrorCode.PARAMS_ERROR);
        Long brandId = productAddRequest.getBrandId();
        String modelName = productAddRequest.getModelName();
        ThrowUtils.throwIf(brandId == null || brandId <= 0, ErrorCode.PARAMS_ERROR, "品牌ID不能为空");
        ThrowUtils.throwIf(modelName == null || modelName.trim().isEmpty(), ErrorCode.PARAMS_ERROR, "型号名称不能为空");

        Long productId = productService.addProduct(brandId, modelName);
        return ResultUtils.success(productId);
    }

    /**
     * 修改商品
     */
    @PostMapping("/update")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> updateProduct(@RequestBody ProductUpdateRequest productUpdateRequest) {
        if (productUpdateRequest == null || productUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long productId = productUpdateRequest.getId();
        Long newBrandId = productUpdateRequest.getBrandId();
        String newModelName = productUpdateRequest.getModelName();
        ThrowUtils.throwIf(newBrandId == null || newBrandId <= 0, ErrorCode.PARAMS_ERROR, "品牌ID不能为空");
        ThrowUtils.throwIf(newModelName == null || newModelName.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "型号名称不能为空");

        boolean result = productService.updateProduct(productId, newBrandId, newModelName);
        return ResultUtils.success(result);
    }

    /**
     * 下架商品
     */
    @PostMapping("/offline")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> offlineProduct(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = productService.toggleProductStatus(deleteRequest.getId(), 0);
        return ResultUtils.success(result);
    }

    /**
     * 上架商品
     */
    @PostMapping("/online")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> onlineProduct(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = productService.toggleProductStatus(deleteRequest.getId(), 1);
        return ResultUtils.success(result);
    }

    /**
     * 逻辑删除商品
     */
    @PostMapping("/delete")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> deleteProduct(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = productService.deleteProduct(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 分页获取商品列表（仅管理员）
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<ProductVO>> listProductByPage(@RequestBody ProductQueryRequest productQueryRequest) {
        ThrowUtils.throwIf(productQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = productQueryRequest.getCurrent();
        long pageSize = productQueryRequest.getPageSize();
        Page<Product> productPage = productService.page(new Page<>(current, pageSize),
                productService.getQueryWrapper(productQueryRequest));
        Page<ProductVO> productVOPage = new Page<>(current, pageSize, productPage.getTotal());
        List<ProductVO> productVOList = productService.getProductVOList(productPage.getRecords());
        productVOPage.setRecords(productVOList);
        return ResultUtils.success(productVOPage);
    }

    /**
     * 获取所有上架商品列表（公开接口）
     */
    @PostMapping("/list/online")
    public BaseResponse<List<ProductVO>> listOnlineProducts() {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1);
        queryWrapper.eq("isDelete", 0);
        queryWrapper.orderByAsc("brandName", "modelName");
        List<Product> productList = productService.list(queryWrapper);
        List<ProductVO> productVOList = productService.getProductVOList(productList);
        return ResultUtils.success(productVOList);
    }
}