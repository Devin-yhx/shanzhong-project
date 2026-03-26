package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.outletmapping.OutletMappingQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.OutletPriceMapping;
import com.shanzhong.shanzhongprojectback.model.vo.OutletMappingVO;

/**
* @author 19148
* @description 针对表【outletPriceMapping(网点与价格模板绑定表)】的数据库操作Service
* @createDate 2026-03-05 19:00:00
*/
public interface OutletPriceMappingService extends IService<OutletPriceMapping> {

    /**
     * 获取网点绑价分页列表
     *
     * @param request 查询请求
     * @return 分页结果
     */
    Page<OutletMappingVO> getOutletMappingPage(OutletMappingQueryRequest request);

    /**
     * 为网点绑定/修改模板
     *
     * @param outletId 网点ID
     * @param templateId 模板ID
     * @param applyMonth 生效月份
     * @return 是否成功
     */
    boolean bindOutletTemplate(Long outletId, Long templateId, String applyMonth);

    /**
     * 解绑网点的模板
     *
     * @param outletId 网点ID
     * @param applyMonth 生效月份
     * @return 是否成功
     */
    boolean unbindOutletTemplate(Long outletId, String applyMonth);

    /**
     * 删除网点的价格模板绑定
     *
     * @param id 绑定记录ID
     * @return 是否成功
     */
    boolean deleteOutletMapping(Long id);

    /**
     * 获取查询条件包装器
     *
     * @param request 查询请求
     * @return 查询条件包装器
     */
    QueryWrapper<OutletPriceMapping> getQueryWrapper(OutletMappingQueryRequest request);
}