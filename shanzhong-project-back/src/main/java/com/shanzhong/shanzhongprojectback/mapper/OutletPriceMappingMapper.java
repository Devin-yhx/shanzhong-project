package com.shanzhong.shanzhongprojectback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.model.dto.outletmapping.OutletMappingQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.OutletPriceMapping;
import com.shanzhong.shanzhongprojectback.model.vo.OutletMappingVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 19148
* @description 针对表【outletPriceMapping(网点与价格模板绑定表)】的数据库操作Mapper
* @createDate 2026-03-05 19:05:51
* @Entity com.shanzhong.shanzhongprojectback.model.entity.OutletPriceMapping
*/
public interface OutletPriceMappingMapper extends BaseMapper<OutletPriceMapping> {

    /**
     * 查询网点绑价分页列表
     *
     * @param page 分页参数
     * @param request 查询条件
     * @return 分页结果
     */
    Page<OutletMappingVO> selectOutletMappingPage(Page<OutletMappingVO> page, 
                                                  @Param("request") OutletMappingQueryRequest request);

    /**
     * 根据网点ID查询绑定关系
     *
     * @param outletId 网点ID
     * @return 绑定关系
     */
    OutletPriceMapping selectByOutletId(@Param("outletId") Long outletId);

    /**
     * 批量查询网点绑定关系
     *
     * @param outletIds 网点ID列表
     * @return 绑定关系列表
     */
    List<OutletPriceMapping> selectByOutletIds(@Param("outletIds") List<Long> outletIds);
}
