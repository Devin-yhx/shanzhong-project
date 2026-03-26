package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.BrandMapper;
import com.shanzhong.shanzhongprojectback.mapper.ProductMapper;
import com.shanzhong.shanzhongprojectback.model.dto.product.ProductQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Brand;
import com.shanzhong.shanzhongprojectback.model.entity.Product;
import com.shanzhong.shanzhongprojectback.model.vo.ProductVO;
import com.shanzhong.shanzhongprojectback.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【product(商品明细表)】的数据库操作Service实现
* @createDate 2026-03-05 19:03:40
*/
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product>
    implements ProductService{

    @Resource
    private BrandMapper brandMapper;

    @Override
    public Long addProduct(Long brandId, String modelName) {
        // 前置校验：品牌是否存在
        Brand brand = brandMapper.selectById(brandId);
        if (brand == null || brand.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "选择的品牌不存在或已被删除！");
        }

        // 组合唯一性校验：同一个品牌下，型号不能重复
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("brandId", brandId);
        queryWrapper.eq("modelName", modelName);
        queryWrapper.eq("isDelete", 0);
        Product existingProduct = this.getOne(queryWrapper);
        if (existingProduct != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该品牌下已存在相同的型号，请勿重复录入！");
        }

        // 创建商品（注意冗余存储 brandName）
        Product product = new Product();
        product.setBrandId(brandId);
        product.setBrandName(brand.getBrandName()); // 冗余字段，方便前端直接展示，不用连表
        product.setModelName(modelName);
        product.setStatus(1); // 默认上架
        product.setIsDelete(0);
        product.setEditTime(new Date());
        product.setCreateTime(new Date());
        product.setUpdateTime(new Date());

        boolean saved = this.save(product);
        if (!saved) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "新增商品失败");
        }

        return product.getId();
    }

    @Override
    public boolean updateProduct(Long productId, Long newBrandId, String newModelName) {
        // 同样要做排除自己后的组合唯一性校验
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("brandId", newBrandId);
        queryWrapper.eq("modelName", newModelName);
        queryWrapper.ne("id", productId);
        queryWrapper.eq("isDelete", 0);
        Product conflictProduct = this.getOne(queryWrapper);
        if (conflictProduct != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "修改后的型号在该品牌下已存在！");
        }

        // 重新获取品牌名称（以防财务把该商品的所属品牌也改了）
        Brand newBrand = brandMapper.selectById(newBrandId);
        if (newBrand == null || newBrand.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "选择的品牌不存在或已被删除！");
        }

        // 更新商品
        Product product = this.getById(productId);
        if (product == null || product.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "商品不存在");
        }

        product.setBrandId(newBrandId);
        product.setBrandName(newBrand.getBrandName()); // 更新冗余字段
        product.setModelName(newModelName);
        product.setEditTime(new Date());
        product.setUpdateTime(new Date());

        return this.updateById(product);
    }

    @Override
    public boolean toggleProductStatus(Long productId, Integer targetStatus) {
        // 校验商品是否存在
        Product product = this.getById(productId);
        if (product == null || product.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "商品不存在！");
        }

        // 状态变更为下架 (0) 或 上架 (1)
        if (!(targetStatus == 0 || targetStatus == 1)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态值不合法，只能是0或1");
        }

        product.setStatus(targetStatus);
        product.setEditTime(new Date());
        product.setUpdateTime(new Date());

        return this.updateById(product);
    }

    @Override
    public boolean deleteProduct(Long productId) {
        // 校验商品是否存在
        Product product = this.getById(productId);
        if (product == null || product.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "商品不存在！");
        }

        // 逻辑删除商品
        product.setIsDelete(1);
        product.setEditTime(new Date());
        product.setUpdateTime(new Date());

        return this.updateById(product);
    }

    @Override
    public QueryWrapper<Product> getQueryWrapper(ProductQueryRequest productQueryRequest) {
        if (productQueryRequest == null) {
            return new QueryWrapper<>();
        }

        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        Long id = productQueryRequest.getId();
        Long brandId = productQueryRequest.getBrandId();
        String brandName = productQueryRequest.getBrandName();
        String modelName = productQueryRequest.getModelName();
        Integer status = productQueryRequest.getStatus();

        if (id != null) {
            queryWrapper.eq("id", id);
        }
        if (brandId != null) {
            queryWrapper.eq("brandId", brandId);
        }
        if (brandName != null && !brandName.trim().isEmpty()) {
            queryWrapper.like("brandName", brandName.trim());
        }
        if (modelName != null && !modelName.trim().isEmpty()) {
            queryWrapper.like("modelName", modelName.trim());
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        return queryWrapper;
    }

    @Override
    public List<ProductVO> getProductVOList(List<Product> productList) {
        if (productList == null) {
            return null;
        }
        return productList.stream()
                .map(product -> {
                    if (product == null) {
                        return null;
                    }
                    ProductVO productVO = new ProductVO();
                    BeanUtils.copyProperties(product, productVO);
                    return productVO;
                })
                .collect(Collectors.toList());
    }
}