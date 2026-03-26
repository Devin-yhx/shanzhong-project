package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplate.PriceTemplateQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplate;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateVO;

import java.util.List;

/**
* @author 19148
* @description 针对表【priceTemplate(价格模板表)】的数据库操作Service
* @createDate 2026-03-05 19:04:59
*/
public interface PriceTemplateService extends IService<PriceTemplate> {

    /**
     * 新增价格模板
     * @param templateName 模板名称
     * @param remark 备注说明
     * @param applyMonth 生效月份
     * @return 模板ID
     */
    Long addPriceTemplate(String templateName, String remark, String applyMonth);

    /**
     * 修改价格模板
     * @param id 模板ID
     * @param templateName 模板名称
     * @param remark 备注说明
     * @param applyMonth 生效月份
     * @return 是否成功
     */
    boolean updatePriceTemplate(Long id, String templateName, String remark, String applyMonth);

    /**
     * 删除价格模板
     * @param id 模板ID
     * @return 是否成功
     */
    boolean deletePriceTemplate(Long id);

    /**
     * 获取查询条件
     * @param priceTemplateQueryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper<PriceTemplate> getQueryWrapper(PriceTemplateQueryRequest priceTemplateQueryRequest);

    /**
     * 获取价格模板VO列表（包含商品数量和网点数量统计）
     * @param priceTemplateList 价格模板实体列表
     * @return 价格模板VO列表
     */
    List<PriceTemplateVO> getPriceTemplateVOList(List<PriceTemplate> priceTemplateList);
}
