package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.OutletPriceMappingMapper;
import com.shanzhong.shanzhongprojectback.mapper.PriceTemplateDetailMapper;
import com.shanzhong.shanzhongprojectback.mapper.PriceTemplateMapper;
import com.shanzhong.shanzhongprojectback.model.dto.pricetemplate.PriceTemplateQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.OutletPriceMapping;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplate;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplateDetail;
import com.shanzhong.shanzhongprojectback.model.vo.PriceTemplateVO;
import com.shanzhong.shanzhongprojectback.service.PriceTemplateService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【priceTemplate(价格模板表)】的数据库操作Service实现
* @createDate 2026-03-05 19:00:00
*/
@Service
public class PriceTemplateServiceImpl extends ServiceImpl<PriceTemplateMapper, PriceTemplate>
    implements PriceTemplateService{

    @Resource
    private PriceTemplateDetailMapper priceTemplateDetailMapper;

    @Resource
    private OutletPriceMappingMapper outletPriceMappingMapper;

    @Override
    public Long addPriceTemplate(String templateName, String remark, String applyMonth) {
        // 唯一性校验
        QueryWrapper<PriceTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("templateName", templateName);
        queryWrapper.eq("isDelete", 0);
        PriceTemplate existingTemplate = this.getOne(queryWrapper);
        if (existingTemplate != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "该模板名称已存在，请勿重复添加！");
        }

        // 创建价格模板
        PriceTemplate priceTemplate = new PriceTemplate();
        priceTemplate.setTemplateName(templateName);
        priceTemplate.setRemark(remark);
        priceTemplate.setApplyMonth(applyMonth);
        priceTemplate.setEditTime(new Date());
        priceTemplate.setIsDelete(0);

        boolean saved = this.save(priceTemplate);
        if (!saved) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "新增价格模板失败");
        }

        return priceTemplate.getId();
    }

    @Override
    public boolean updatePriceTemplate(Long id, String templateName, String remark, String applyMonth) {
        // 排除自己后的唯一性校验
        QueryWrapper<PriceTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("templateName", templateName);
        queryWrapper.ne("id", id);
        queryWrapper.eq("isDelete", 0);
        PriceTemplate conflictTemplate = this.getOne(queryWrapper);
        if (conflictTemplate != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "修改后的模板名称与其他模板冲突！");
        }

        // 更新价格模板
        PriceTemplate priceTemplate = this.getById(id);
        if (priceTemplate == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "价格模板不存在");
        }

        priceTemplate.setTemplateName(templateName);
        priceTemplate.setRemark(remark);
        priceTemplate.setApplyMonth(applyMonth);
        priceTemplate.setEditTime(new Date());

        return this.updateById(priceTemplate);
    }

    @Override
    public boolean deletePriceTemplate(Long id) {
        // 校验：是否在priceTemplateDetail中配置了明细
        QueryWrapper<PriceTemplateDetail> detailQueryWrapper = new QueryWrapper<>();
        detailQueryWrapper.eq("templateId", id);
        Long detailCount = priceTemplateDetailMapper.selectCount(detailQueryWrapper);
        if (detailCount > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, 
                "该模板下已配置了商品明细，禁止删除！请先删除相关商品明细。");
        }

        // 校验：是否在outletPriceMapping中绑定了网点
        QueryWrapper<OutletPriceMapping> mappingQueryWrapper = new QueryWrapper<>();
        mappingQueryWrapper.eq("templateId", id);
        Long mappingCount = outletPriceMappingMapper.selectCount(mappingQueryWrapper);
        if (mappingCount > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, 
                "该模板已绑定到网点，禁止删除！请先解除网点绑定。");
        }

        // 逻辑删除价格模板
        PriceTemplate priceTemplate = this.getById(id);
        if (priceTemplate == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "价格模板不存在");
        }

        priceTemplate.setIsDelete(1);

        return this.updateById(priceTemplate);
    }

    @Override
    public QueryWrapper<PriceTemplate> getQueryWrapper(PriceTemplateQueryRequest priceTemplateQueryRequest) {
        if (priceTemplateQueryRequest == null) {
            return new QueryWrapper<>();
        }

        QueryWrapper<PriceTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        Long id = priceTemplateQueryRequest.getId();
        String templateName = priceTemplateQueryRequest.getTemplateName();
        String applyMonth = priceTemplateQueryRequest.getApplyMonth();

        if (id != null) {
            queryWrapper.eq("id", id);
        }
        if (templateName != null && !templateName.trim().isEmpty()) {
            queryWrapper.like("templateName", templateName.trim());
        }
        if (applyMonth != null && !applyMonth.trim().isEmpty()) {
            queryWrapper.eq("applyMonth", applyMonth.trim());
        }

        return queryWrapper;
    }

    @Override
    public List<PriceTemplateVO> getPriceTemplateVOList(List<PriceTemplate> priceTemplateList) {
        if (priceTemplateList == null) {
            return null;
        }
        
        return priceTemplateList.stream()
                .map(priceTemplate -> {
                    if (priceTemplate == null) {
                        return null;
                    }
                    PriceTemplateVO priceTemplateVO = new PriceTemplateVO();
                    BeanUtils.copyProperties(priceTemplate, priceTemplateVO);
                    
                    // 统计该模板下已配置的商品数量
                    QueryWrapper<PriceTemplateDetail> detailQueryWrapper = new QueryWrapper<>();
                    detailQueryWrapper.eq("templateId", priceTemplate.getId());
                    Long productCount = priceTemplateDetailMapper.selectCount(detailQueryWrapper);
                    priceTemplateVO.setProductCount(productCount != null ? productCount.intValue() : 0);
                    
                    // 统计已绑定的网点数量
                    QueryWrapper<OutletPriceMapping> mappingQueryWrapper = new QueryWrapper<>();
                    mappingQueryWrapper.eq("templateId", priceTemplate.getId());
                    Long outletCount = outletPriceMappingMapper.selectCount(mappingQueryWrapper);
                    priceTemplateVO.setOutletCount(outletCount != null ? outletCount.intValue() : 0);
                    
                    return priceTemplateVO;
                })
                .collect(Collectors.toList());
    }
}
