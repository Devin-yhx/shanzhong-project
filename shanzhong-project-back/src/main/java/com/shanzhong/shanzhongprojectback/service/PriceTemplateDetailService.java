package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.PriceTemplateDetailBatchSaveRequest;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.PriceTemplateDetailRemoveRequest;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplateDetail;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateDetailVO;

import java.util.List;

/**
* @author 19148
* @description 针对表【priceTemplateDetail(价格模板明细表)】的数据库操作Service
* @createDate 2026-03-05 19:05:25
*/
public interface PriceTemplateDetailService extends IService<PriceTemplateDetail> {

    /**
     * 获取模板下属商品及价格列表
     *
     * @param templateId 模板ID
     * @return 商品价格列表
     */
    List<PriceTemplateDetailVO> listByTemplateId(Long templateId);

    /**
     * 批量保存/修改明细
     *
     * @param request 批量保存请求
     * @return 是否成功
     */
    boolean saveBatchDetail(PriceTemplateDetailBatchSaveRequest request);

    /**
     * 移除某个商品的定价
     *
     * @param request 移除请求
     * @return 是否成功
     */
    boolean removeDetail(PriceTemplateDetailRemoveRequest request);
}
