package com.shanzhong.shanzhongprojectback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanzhong.shanzhongprojectback.annotation.AuthCheck;
import com.shanzhong.shanzhongprojectback.common.BaseResponse;
import com.shanzhong.shanzhongprojectback.common.DeleteRequest;
import com.shanzhong.shanzhongprojectback.common.ResultUtils;
import com.shanzhong.shanzhongprojectback.constant.UserConstant;
import com.shanzhong.shanzhongprojectback.exception.BusinessException;
import com.shanzhong.shanzhongprojectback.exception.ErrorCode;
import com.shanzhong.shanzhongprojectback.exception.ThrowUtils;
import com.shanzhong.shanzhongprojectback.model.dto.outlet.OutletAddRequest;
import com.shanzhong.shanzhongprojectback.model.dto.outlet.OutletQueryRequest;
import com.shanzhong.shanzhongprojectback.model.dto.outlet.OutletStatusUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.dto.outlet.OutletUpdateRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Outlet;
import com.shanzhong.shanzhongprojectback.model.vo.OutletVO;
import com.shanzhong.shanzhongprojectback.service.OutletService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/outlet")
public class OutletController {

    @Resource
    private OutletService outletService;

    /**
     * 新增网点
     */
    @PostMapping("/add")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Long> addOutlet(@RequestBody OutletAddRequest outletAddRequest) {
        ThrowUtils.throwIf(outletAddRequest == null, ErrorCode.PARAMS_ERROR);
        String outletName = outletAddRequest.getOutletName();
        String city = outletAddRequest.getCity();
        ThrowUtils.throwIf(outletName == null || outletName.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "网点名称不能为空");
        ThrowUtils.throwIf(city == null || city.trim().isEmpty(), 
            ErrorCode.PARAMS_ERROR, "所在城市不能为空");

        Long outletId = outletService.addOutlet(
            outletName.trim(),
            city.trim(),
            outletAddRequest.getContactPerson(),
            outletAddRequest.getContactPhone(),
            outletAddRequest.getStatus()
        );
        return ResultUtils.success(outletId);
    }

    /**
     * 修改网点基本信息
     */
    @PostMapping("/update")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> updateOutlet(@RequestBody OutletUpdateRequest outletUpdateRequest) {
        if (outletUpdateRequest == null || outletUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long outletId = outletUpdateRequest.getId();
        String newOutletName = outletUpdateRequest.getOutletName();
        String newCity = outletUpdateRequest.getCity();
        
        // 如果传了网点名称，不能为空
        if (newOutletName != null && newOutletName.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "网点名称不能为空");
        }
        // 如果传了城市，不能为空
        if (newCity != null && newCity.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "所在城市不能为空");
        }

        // 检查状态字段，如果前端传了状态变更，应该拦截并提示去调用专门的启用/禁用接口
        if (outletUpdateRequest.getStatus() != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, 
                "状态变更请使用专门的启用/禁用接口，不要混在基本信息修改中");
        }

        boolean result = outletService.updateOutlet(
            outletId,
            newOutletName != null ? newOutletName.trim() : null,
            newCity != null ? newCity.trim() : null,
            outletUpdateRequest.getContactPerson(),
            outletUpdateRequest.getContactPhone()
        );
        return ResultUtils.success(result);
    }

    /**
     * 停用/删除网点（硬核校验）
     */
    @PostMapping("/disableOrDelete")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> disableOrDeleteOutlet(@RequestBody DeleteRequest deleteRequest) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        boolean result = outletService.disableOrDeleteOutlet(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 启用网点
     */
    @PostMapping("/enable")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> enableOutlet(@RequestBody OutletStatusUpdateRequest statusUpdateRequest) {
        if (statusUpdateRequest == null || statusUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        if (statusUpdateRequest.getStatus() == null || statusUpdateRequest.getStatus() != 1) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "启用操作状态必须为1");
        }
        
        boolean result = outletService.enableOutlet(statusUpdateRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 禁用网点（简单禁用，不做硬核校验）
     */
    @PostMapping("/disable")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Boolean> disableOutlet(@RequestBody OutletStatusUpdateRequest statusUpdateRequest) {
        if (statusUpdateRequest == null || statusUpdateRequest.getId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        if (statusUpdateRequest.getStatus() == null || statusUpdateRequest.getStatus() != 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "禁用操作状态必须为0");
        }
        
        boolean result = outletService.disableOutlet(statusUpdateRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 分页获取网点列表（仅管理员）
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<Page<OutletVO>> listOutletByPage(@RequestBody OutletQueryRequest outletQueryRequest) {
        ThrowUtils.throwIf(outletQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = outletQueryRequest.getCurrent();
        long pageSize = outletQueryRequest.getPageSize();
        Page<Outlet> outletPage = outletService.page(new Page<>(current, pageSize),
                outletService.getQueryWrapper(outletQueryRequest));
        Page<OutletVO> outletVOPage = new Page<>(current, pageSize, outletPage.getTotal());
        List<OutletVO> outletVOList = outletService.getOutletVOList(outletPage.getRecords());
        outletVOPage.setRecords(outletVOList);
        return ResultUtils.success(outletVOPage);
    }

    /**
     * 获取所有网点列表（简单查询，用于下拉选择等场景）
     */
    @PostMapping("/list/all")
    @AuthCheck(mustRoles = {UserConstant.ADMIN_ROLE, UserConstant.FINANCE_ROLE})
    public BaseResponse<List<OutletVO>> listAllOutlets(@RequestBody OutletQueryRequest outletQueryRequest) {
        List<Outlet> outletList = outletService.list(outletService.getQueryWrapper(outletQueryRequest));
        List<OutletVO> outletVOList = outletService.getOutletVOList(outletList);
        return ResultUtils.success(outletVOList);
    }

    /**
     * 模糊查询网点列表（用于注册页面下拉选择，无需权限）
     */
    @PostMapping("/list/like")
    public BaseResponse<List<OutletVO>> listLikeOutlets(@RequestBody OutletQueryRequest outletQueryRequest) {
        // 只允许查询状态为正常的网点
        if (outletQueryRequest == null) {
            outletQueryRequest = new OutletQueryRequest();
        }
        outletQueryRequest.setStatus(1); // 只查询正常状态的网点
        
        List<Outlet> outletList = outletService.list(outletService.getQueryWrapper(outletQueryRequest));
        List<OutletVO> outletVOList = outletService.getOutletVOList(outletList);
        return ResultUtils.success(outletVOList);
    }
}