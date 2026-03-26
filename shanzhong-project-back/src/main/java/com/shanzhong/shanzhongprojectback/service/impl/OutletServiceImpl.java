package com.shanzhong.shanzhongprojectback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.mapper.OrderMapper;
import com.shanzhong.shanzhongprojectback.mapper.OutletMapper;
import com.shanzhong.shanzhongprojectback.mapper.StatementMapper;
import com.shanzhong.shanzhongprojectback.mapper.UserMapper;
import com.shanzhong.shanzhongprojectback.model.dto.outlet.OutletQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Order;
import com.shanzhong.shanzhongprojectback.model.entity.Outlet;
import com.shanzhong.shanzhongprojectback.model.entity.Statement;
import com.shanzhong.shanzhongprojectback.model.entity.User;
import com.shanzhong.shanzhongprojectback.model.vo.OutletVO;
import com.shanzhong.shanzhongprojectback.service.OutletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 19148
* @description 针对表【outlet(Outlet表)】的数据库操作Service实现
* @createDate 2026-03-05 19:00:00
*/
@Service
public class OutletServiceImpl extends ServiceImpl<OutletMapper, Outlet>
    implements OutletService{

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private StatementMapper statementMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOutlet(String outletName, String city, String contactPerson, String contactPhone, Integer status) {
        // 名称唯一性校验
        QueryWrapper<Outlet> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("outletName", outletName);
        queryWrapper.eq("isDelete", 0);
        Long count = this.baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "系统内已有同名网点，请检查！");
        }

        // 创建网点
        Outlet outlet = new Outlet();
        outlet.setOutletName(outletName);
        outlet.setCity(city);
        outlet.setContactPerson(contactPerson);
        outlet.setContactPhone(contactPhone);
        outlet.setStatus(status != null ? status : 1); // 默认启用
        outlet.setEditTime(new Date());
        outlet.setCreateTime(new Date());
        outlet.setUpdateTime(new Date());
        outlet.setIsDelete(0);

        this.save(outlet);
        return outlet.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOutlet(Long outletId, String newOutletName, String newCity, 
                               String newContactPerson, String newContactPhone) {
        // 1. 存在性校验
        Outlet outlet = this.getById(outletId);
        if (outlet == null || outlet.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "要修改的网点不存在或已被删除！");
        }

        // 2. 名称唯一性校验（排除自身）
        if (newOutletName != null && !newOutletName.equals(outlet.getOutletName())) {
            QueryWrapper<Outlet> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("outletName", newOutletName);
            queryWrapper.ne("id", outletId);
            queryWrapper.eq("isDelete", 0);
            Long count = this.baseMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "系统内已存在同名的其他网点，请更换名称以防混淆！");
            }
        }

        // 3. 执行更新基本信息
        Outlet updateOutlet = new Outlet();
        updateOutlet.setId(outletId);
        if (newOutletName != null) {
            updateOutlet.setOutletName(newOutletName);
        }
        if (newCity != null) {
            updateOutlet.setCity(newCity);
        }
        if (newContactPerson != null) {
            updateOutlet.setContactPerson(newContactPerson);
        }
        if (newContactPhone != null) {
            updateOutlet.setContactPhone(newContactPhone);
        }
        updateOutlet.setEditTime(new Date());
        updateOutlet.setUpdateTime(new Date());

        return this.updateById(updateOutlet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableOrDeleteOutlet(Long outletId) {
        // 致命校验 1：还有没有没干完活的订单？
        QueryWrapper<Order> orderQueryWrapper = new QueryWrapper<>();
        orderQueryWrapper.eq("outletId", outletId);
        orderQueryWrapper.ne("reconcileStatus", 1);
        orderQueryWrapper.eq("isDelete", 0);
        Long unsettledOrderCount = orderMapper.selectCount(orderQueryWrapper);
        if (unsettledOrderCount > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, 
                "该网点还有未生成账单或未对账的散单，无法停用！");
        }

        // 致命校验 2：有没有正在扯皮的对账单？
        QueryWrapper<Statement> statementQueryWrapper = new QueryWrapper<>();
        statementQueryWrapper.eq("outletId", outletId);
        statementQueryWrapper.in("statementStatus", "DRAFT", "PENDING_OUTLET", "DISPUTED");
        statementQueryWrapper.eq("isDelete", 0);
        Long processingStatementCount = statementMapper.selectCount(statementQueryWrapper);
        if (processingStatementCount > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, 
                "该网点还有未结清的月度对账单，必须等账务两清（对账完成）后才能停用或删除！");
        }

        // 校验通过，执行逻辑删除或状态改为停用
        Outlet outlet = new Outlet();
        outlet.setId(outletId);
        outlet.setStatus(0); // 0-终止合作
        outlet.setEditTime(new Date());
        outlet.setUpdateTime(new Date());
        boolean result = this.updateById(outlet);

        // 【重要联动】：把挂载在这个网点名下的所有登录账号强制拉黑，防止他们继续登录
        if (result) {
            User userUpdate = new User();
            userUpdate.setStatus(0); // 0-禁用
            userUpdate.setUpdateTime(new Date());
            
            QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
            userQueryWrapper.eq("outletId", outletId);
            userQueryWrapper.eq("isDelete", 0);
            userMapper.update(userUpdate, userQueryWrapper);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableOutlet(Long outletId) {
        Outlet outlet = this.getById(outletId);
        if (outlet == null || outlet.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "网点不存在或已被删除！");
        }

        Outlet updateOutlet = new Outlet();
        updateOutlet.setId(outletId);
        updateOutlet.setStatus(1); // 1-正常
        updateOutlet.setEditTime(new Date());
        updateOutlet.setUpdateTime(new Date());

        return this.updateById(updateOutlet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableOutlet(Long outletId) {
        // 调用停用/删除方法，但只做状态变更，不做硬核校验
        Outlet outlet = this.getById(outletId);
        if (outlet == null || outlet.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "网点不存在或已被删除！");
        }

        Outlet updateOutlet = new Outlet();
        updateOutlet.setId(outletId);
        updateOutlet.setStatus(0); // 0-终止合作
        updateOutlet.setEditTime(new Date());
        updateOutlet.setUpdateTime(new Date());

        return this.updateById(updateOutlet);
    }

    @Override
    public QueryWrapper<Outlet> getQueryWrapper(OutletQueryRequest outletQueryRequest) {
        if (outletQueryRequest == null) {
            return new QueryWrapper<>();
        }

        QueryWrapper<Outlet> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("isDelete", 0);

        Long id = outletQueryRequest.getId();
        String outletName = outletQueryRequest.getOutletName();
        String city = outletQueryRequest.getCity();
        String contactPerson = outletQueryRequest.getContactPerson();
        String contactPhone = outletQueryRequest.getContactPhone();
        Integer status = outletQueryRequest.getStatus();

        if (id != null) {
            queryWrapper.eq("id", id);
        }
        if (outletName != null && !outletName.trim().isEmpty()) {
            queryWrapper.like("outletName", outletName.trim());
        }
        if (city != null && !city.trim().isEmpty()) {
            queryWrapper.like("city", city.trim());
        }
        if (contactPerson != null && !contactPerson.trim().isEmpty()) {
            queryWrapper.like("contactPerson", contactPerson.trim());
        }
        if (contactPhone != null && !contactPhone.trim().isEmpty()) {
            queryWrapper.like("contactPhone", contactPhone.trim());
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        // 如果没有设置排序字段，默认按创建时间降序排序（新的在上面）
        String sortField = outletQueryRequest.getSortField();
        if (sortField == null || sortField.trim().isEmpty()) {
            queryWrapper.orderByDesc("createTime");
        }

        return queryWrapper;
    }

    @Override
    public List<OutletVO> getOutletVOList(List<Outlet> outletList) {
        return outletList.stream().map(this::getOutletVO).collect(Collectors.toList());
    }

    private OutletVO getOutletVO(Outlet outlet) {
        if (outlet == null) {
            return null;
        }
        OutletVO outletVO = new OutletVO();
        outletVO.setId(outlet.getId());
        outletVO.setOutletName(outlet.getOutletName());
        outletVO.setCity(outlet.getCity());
        outletVO.setContactPerson(outlet.getContactPerson());
        outletVO.setContactPhone(outlet.getContactPhone());
        outletVO.setStatus(outlet.getStatus());
        outletVO.setEditTime(outlet.getEditTime());
        outletVO.setCreateTime(outlet.getCreateTime());
        outletVO.setUpdateTime(outlet.getUpdateTime());
        return outletVO;
    }
}
