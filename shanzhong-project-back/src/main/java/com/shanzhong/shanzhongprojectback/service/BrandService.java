package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.brand.BrandQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Brand;
import com.shanzhong.shanzhongprojectback.model.vo.BrandVO;

import java.util.List;

/**
* @author 19148
* @description 针对表【brand(品牌字典表)】的数据库操作Service
* @createDate 2026-03-05 19:02:55
*/
public interface BrandService extends IService<Brand> {

    /**
     * 新增品牌
     * @param brandName 品牌名称
     * @return 品牌ID
     */
    Long addBrand(String brandName);

    /**
     * 修改品牌
     * @param brandId 品牌ID
     * @param newBrandName 新的品牌名称
     * @return 是否成功
     */
    boolean updateBrand(Long brandId, String newBrandName);

    /**
     * 删除/停用品牌
     * @param brandId 品牌ID
     * @return 是否成功
     */
    boolean deleteBrand(Long brandId);

    /**
     * 更新品牌状态（启用/禁用）
     * @param brandId 品牌ID
     * @param status 状态：1-启用，0-禁用
     * @return 是否成功
     */
    boolean updateStatus(Long brandId, Integer status);

    /**
     * 获取查询条件
     * @param brandQueryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper<Brand> getQueryWrapper(BrandQueryRequest brandQueryRequest);

    /**
     * 获取品牌VO列表
     * @param brandList 品牌实体列表
     * @return 品牌VO列表
     */
    List<BrandVO> getBrandVOList(List<Brand> brandList);
}
