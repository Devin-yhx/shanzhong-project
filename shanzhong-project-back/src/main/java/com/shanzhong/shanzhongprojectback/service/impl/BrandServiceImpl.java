package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.BrandMapper;
import com.shanzhong.shanzhongprojectback.mapper.ProductMapper;
import com.shanzhong.shanzhongprojectback.model.dto.brand.BrandQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Brand;
import com.shanzhong.shanzhongprojectback.model.entity.Product;
import com.shanzhong.shanzhongprojectback.model.vo.BrandVO;
import com.shanzhong.shanzhongprojectback.service.BrandService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【brand(品牌字典表)】的数据库操作Service实现
* @createDate 2026-03-05 19:02:55
*/
@Service
public class BrandServiceImpl extends ServiceImpl<BrandMapper, Brand>
    implements BrandService{

    @Resource
    private ProductMapper productMapper;

    @Override
    public Long addBrand(String brandName) {
        // 唯一性校验
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("brandName", brandName);
        queryWrapper.eq("isDelete", 0);
        Brand existingBrand = this.getOne(queryWrapper);
        if (existingBrand != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该品牌名称已存在，请勿重复添加！");
        }

        // 创建品牌
        Brand brand = new Brand();
        brand.setBrandName(brandName);
        brand.setStatus(1); // 默认启用
        brand.setIsDelete(0);

        boolean saved = this.save(brand);
        if (!saved) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "新增品牌失败");
        }

        return brand.getId();
    }

    @Override
    public boolean updateBrand(Long brandId, String newBrandName) {
        // 排除自己后的唯一性校验
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("brandName", newBrandName);
        queryWrapper.ne("id", brandId);
        queryWrapper.eq("isDelete", 0);
        Brand conflictBrand = this.getOne(queryWrapper);
        if (conflictBrand != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "修改后的品牌名称与其他品牌冲突！");
        }

        // 更新品牌
        Brand brand = this.getById(brandId);
        if (brand == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "品牌不存在");
        }

        brand.setBrandName(newBrandName);

        return this.updateById(brand);
    }

    @Override
    public boolean deleteBrand(Long brandId) {
        // 校验：是否有商品还在用这个品牌？
        QueryWrapper<Product> productQueryWrapper = new QueryWrapper<>();
        productQueryWrapper.eq("brandId", brandId);
        productQueryWrapper.eq("isDelete", 0);
        Long productCount = productMapper.selectCount(productQueryWrapper);
        if (productCount > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, 
                "该品牌下还有绑定的商品，禁止直接删除！请先转移或下架相关商品。");
        }

        // 逻辑删除品牌
        Brand brand = this.getById(brandId);
        if (brand == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "品牌不存在");
        }

        brand.setIsDelete(1);

        return this.updateById(brand);
    }

    @Override
    public boolean updateStatus(Long brandId, Integer status) {
        // 校验品牌是否存在
        Brand brand = this.getById(brandId);
        if (brand == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "品牌不存在");
        }

        // 校验状态值
        if (status != 0 && status != 1) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态值无效");
        }

        brand.setStatus(status);

        return this.updateById(brand);
    }

    @Override
    public QueryWrapper<Brand> getQueryWrapper(BrandQueryRequest brandQueryRequest) {
        if (brandQueryRequest == null) {
            return new QueryWrapper<>();
        }

        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        Long id = brandQueryRequest.getId();
        String brandName = brandQueryRequest.getBrandName();
        Integer status = brandQueryRequest.getStatus();

        if (id != null) {
            queryWrapper.eq("id", id);
        }
        if (brandName != null && !brandName.trim().isEmpty()) {
            queryWrapper.like("brandName", brandName.trim());
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        return queryWrapper;
    }

    @Override
    public List<BrandVO> getBrandVOList(List<Brand> brandList) {
        if (brandList == null) {
            return null;
        }
        return brandList.stream()
                .map(brand -> {
                    if (brand == null) {
                        return null;
                    }
                    BrandVO brandVO = new BrandVO();
                    BeanUtils.copyProperties(brand, brandVO);
                    return brandVO;
                })
                .collect(Collectors.toList());
    }
}
