package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.OutletMapper;
import com.shanzhong.shanzhongprojectback.mapper.OutletPriceMappingMapper;
import com.shanzhong.shanzhongprojectback.mapper.PriceTemplateMapper;
import com.shanzhong.shanzhongprojectback.model.dto.outletmapping.OutletMappingQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Outlet;
import com.shanzhong.shanzhongprojectback.model.entity.OutletPriceMapping;
import com.shanzhong.shanzhongprojectback.model.entity.PriceTemplate;
import com.shanzhong.shanzhongprojectback.model.vo.OutletMappingVO;
import com.shanzhong.shanzhongprojectback.service.OutletPriceMappingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【outletPriceMapping(网点与价格模板绑定表)】的数据库操作Service实现
* @createDate 2026-03-05 19:00:00
*/
@Service
public class OutletPriceMappingServiceImpl extends ServiceImpl<OutletPriceMappingMapper, OutletPriceMapping>
    implements OutletPriceMappingService {

    @Resource
    private OutletMapper outletMapper;

    @Resource
    private PriceTemplateMapper priceTemplateMapper;

    @Override
    public Page<OutletMappingVO> getOutletMappingPage(OutletMappingQueryRequest request) {
        long current = request.getCurrent();
        long pageSize = request.getPageSize();
        
        // 使用Mapper的自定义SQL查询
        Page<OutletMappingVO> page = new Page<>(current, pageSize);
        return baseMapper.selectOutletMappingPage(page, request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindOutletTemplate(Long outletId, Long templateId, String applyMonth) {
        // 参数校验
        if (outletId == null || outletId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "网点ID不能为空");
        }
        if (templateId == null || templateId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "模板ID不能为空");
        }
        if (applyMonth == null || applyMonth.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "生效月份不能为空");
        }
        
        // 检查网点是否存在且未删除
        Outlet outlet = outletMapper.selectById(outletId);
        if (outlet == null || outlet.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "网点不存在或已被删除");
        }
        
        // 检查网点状态
        if (outlet.getStatus() != 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "网点状态异常，无法绑定模板");
        }
        
        // 检查模板是否存在且未删除
        PriceTemplate template = priceTemplateMapper.selectById(templateId);
        if (template == null || template.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "价格模板不存在或已被删除");
        }
        
        // 查询是否已存在绑定关系（按 outletId + applyMonth 组合查询）
        LambdaQueryWrapper<OutletPriceMapping> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(OutletPriceMapping::getOutletId, outletId)
                   .eq(OutletPriceMapping::getApplyMonth, applyMonth);
        OutletPriceMapping existingMapping = this.getOne(queryWrapper);
        
        if (existingMapping != null) {
            // 更新现有绑定
            existingMapping.setTemplateId(templateId);
            existingMapping.setApplyMonth(applyMonth);
            existingMapping.setEditTime(new Date());
            return this.updateById(existingMapping);
        } else {
            // 新增绑定
            OutletPriceMapping newMapping = new OutletPriceMapping();
            newMapping.setOutletId(outletId);
            newMapping.setTemplateId(templateId);
            newMapping.setApplyMonth(applyMonth);
            newMapping.setEditTime(new Date());
            return this.save(newMapping);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unbindOutletTemplate(Long outletId, String applyMonth) {
        // 参数校验
        if (outletId == null || outletId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "网点ID不能为空");
        }
        if (applyMonth == null || applyMonth.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "生效月份不能为空");
        }
        
        // 查询绑定关系
        LambdaQueryWrapper<OutletPriceMapping> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(OutletPriceMapping::getOutletId, outletId)
                   .eq(OutletPriceMapping::getApplyMonth, applyMonth);
        OutletPriceMapping mapping = this.getOne(queryWrapper);
        
        if (mapping == null) {
            // 没有绑定关系，直接返回成功
            return true;
        }
        
        // 物理删除绑定关系
        return this.removeById(mapping.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOutletMapping(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "ID 不能为空");
        }
        
        // 查询绑定关系
        OutletPriceMapping mapping = this.getById(id);
        if (mapping == null) {
            // 没有绑定关系，直接返回成功
            return true;
        }
        
        // 物理删除绑定关系
        return this.removeById(id);
    }

    @Override
    public QueryWrapper<OutletPriceMapping> getQueryWrapper(OutletMappingQueryRequest request) {
        QueryWrapper<OutletPriceMapping> queryWrapper = new QueryWrapper<>();
        if (request == null) {
            return queryWrapper;
        }
        
        // 根据生效月份查询
        String applyMonth = request.getApplyMonth();
        if (applyMonth != null && !applyMonth.trim().isEmpty()) {
            queryWrapper.eq("applyMonth", applyMonth.trim());
        }
        
        return queryWrapper;
    }

    /**
     * 根据网点ID列表查询绑定关系
     */
    private Map<Long, OutletPriceMapping> getMappingByOutletIds(List<Long> outletIds) {
        if (outletIds.isEmpty()) {
            return new java.util.HashMap<>();
        }
        
        LambdaQueryWrapper<OutletPriceMapping> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.in(OutletPriceMapping::getOutletId, outletIds);
        
        List<OutletPriceMapping> mappings = this.list(queryWrapper);
        return mappings.stream()
                .collect(Collectors.toMap(OutletPriceMapping::getOutletId, mapping -> mapping));
    }

    /**
     * 根据模板ID列表查询模板信息
     */
    private Map<Long, PriceTemplate> getTemplateMapByIds(List<Long> templateIds) {
        if (templateIds.isEmpty()) {
            return new java.util.HashMap<>();
        }
        
        QueryWrapper<PriceTemplate> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", templateIds);
        
        List<PriceTemplate> templates = priceTemplateMapper.selectList(queryWrapper);
        return templates.stream()
                .collect(Collectors.toMap(PriceTemplate::getId, template -> template));
    }
}