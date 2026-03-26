package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.mapper.PriceTemplateDetailMapper;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.PriceTemplateDetailBatchSaveRequest;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.PriceTemplateDetailRemoveRequest;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail.ProductPriceDTO;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplateDetail;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateDetailVO;
import com.shanzhong.shanzhongprojectback.service.PriceTemplateDetailService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【priceTemplateDetail(价格模板明细表)】的数据库操作Service实现
* @createDate 2026-03-05 19:05:25
*/
@Service
public class PriceTemplateDetailServiceImpl extends ServiceImpl<PriceTemplateDetailMapper, PriceTemplateDetail>
    implements PriceTemplateDetailService {

    @Override
    public List<PriceTemplateDetailVO> listByTemplateId(Long templateId) {
        return baseMapper.selectDetailListByTemplateId(templateId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchDetail(PriceTemplateDetailBatchSaveRequest request) {
        Long templateId = request.getTemplateId();
        List<ProductPriceDTO> productPriceList = request.getProductPriceList();
        
        if (productPriceList == null || productPriceList.isEmpty()) {
            return true;
        }
        
        // 查询该模板下已有的商品价格记录
        LambdaQueryWrapper<PriceTemplateDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PriceTemplateDetail::getTemplateId, templateId);
        List<PriceTemplateDetail> existingDetails = this.list(queryWrapper);
        
        // 转换为Map便于查找
        Map<Long, PriceTemplateDetail> existingMap = existingDetails.stream()
                .collect(Collectors.toMap(PriceTemplateDetail::getProductId, detail -> detail));
        
        List<PriceTemplateDetail> toSaveOrUpdate = new ArrayList<>();
        Date now = new Date();
        
        for (ProductPriceDTO dto : productPriceList) {
            PriceTemplateDetail detail = existingMap.get(dto.getProductId());
            
            if (detail == null) {
                // 新增记录
                detail = new PriceTemplateDetail();
                detail.setTemplateId(templateId);
                detail.setProductId(dto.getProductId());
                detail.setSettlementPrice(dto.getSettlementPrice());
                detail.setCreateTime(now);
                detail.setUpdateTime(now);
            } else {
                // 更新记录
                detail.setSettlementPrice(dto.getSettlementPrice());
                detail.setEditTime(now);
                detail.setUpdateTime(now);
            }
            
            toSaveOrUpdate.add(detail);
        }
        
        // 使用saveOrUpdateBatch批量保存
        return this.saveOrUpdateBatch(toSaveOrUpdate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeDetail(PriceTemplateDetailRemoveRequest request) {
        LambdaUpdateWrapper<PriceTemplateDetail> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PriceTemplateDetail::getTemplateId, request.getTemplateId())
                .eq(PriceTemplateDetail::getProductId, request.getProductId());
        
        return this.remove(updateWrapper);
    }
}