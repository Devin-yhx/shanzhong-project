package com.shanzhong.shanzhongprojectback.mapper;

import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplateDetail;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateDetailVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author 19148
* @description 针对表【priceTemplateDetail(价格模板明细表)】的数据库操作Mapper
* @createDate 2026-03-05 19:05:25
* @Entity com.shanzhong.shanzhongprojectback.model.entity.PriceTemplateDetail
*/
public interface PriceTemplateDetailMapper extends BaseMapper<PriceTemplateDetail> {

    /**
     * 根据模板ID查询明细列表（包含商品信息）
     *
     * @param templateId 模板ID
     * @return 明细列表
     */
    List<PriceTemplateDetailVO> selectDetailListByTemplateId(Long templateId);
}
