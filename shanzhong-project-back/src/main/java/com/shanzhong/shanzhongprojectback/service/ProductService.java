package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.product.ProductQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Product;
import com.shanzhong.shanzhongprojectback.model.vo.ProductVO;

import java.util.List;

/**
* @author 19148
* @description 针对表【product(商品明细表)】的数据库操作Service
* @createDate 2026-03-05 19:03:40
*/
public interface ProductService extends IService<Product> {

    /**
     * 新增商品
     * @param brandId 品牌ID
     * @param modelName 型号名称
     * @return 商品ID
     */
    Long addProduct(Long brandId, String modelName);

    /**
     * 修改商品
     * @param productId 商品ID
     * @param newBrandId 新的品牌ID
     * @param newModelName 新的型号名称
     * @return 是否成功
     */
    boolean updateProduct(Long productId, Long newBrandId, String newModelName);

    /**
     * 下架/上架商品
     * @param productId 商品ID
     * @param targetStatus 目标状态：1-上架，0-下架
     * @return 是否成功
     */
    boolean toggleProductStatus(Long productId, Integer targetStatus);

    /**
     * 逻辑删除商品
     * @param productId 商品ID
     * @return 是否成功
     */
    boolean deleteProduct(Long productId);

    /**
     * 获取查询条件
     * @param productQueryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper<Product> getQueryWrapper(ProductQueryRequest productQueryRequest);

    /**
     * 获取商品VO列表
     * @param productList 商品实体列表
     * @return 商品VO列表
     */
    List<ProductVO> getProductVOList(List<Product> productList);
}