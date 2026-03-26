package com.shanzhong.shanzhongprojectback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shanzhong.shanzhongprojectback.model.dto.outlet.OutletQueryRequest;
import com.shanzhong.shanzhongprojectback.model.entity.Outlet;
import com.shanzhong.shanzhongprojectback.model.vo.OutletVO;

import java.util.List;

/**
* @author 19148
* @description 针对表【outlet(合作网点表)】的数据库操作Service
* @createDate 2026-03-05 19:04:07
*/
public interface OutletService extends IService<Outlet> {

    /**
     * 新增网点
     * @param outletName 网点名称
     * @param city 所在城市
     * @param contactPerson 联系人
     * @param contactPhone 联系电话
     * @param status 状态
     * @return 网点ID
     */
    Long addOutlet(String outletName, String city, String contactPerson, String contactPhone, Integer status);

    /**
     * 修改网点基本信息
     * @param outletId 网点ID
     * @param newOutletName 新的网点名称
     * @param newCity 新的城市
     * @param newContactPerson 新的联系人
     * @param newContactPhone 新的联系电话
     * @return 是否成功
     */
    boolean updateOutlet(Long outletId, String newOutletName, String newCity, 
                         String newContactPerson, String newContactPhone);

    /**
     * 停用/删除网点（硬核校验）
     * @param outletId 网点ID
     * @return 是否成功
     */
    boolean disableOrDeleteOutlet(Long outletId);

    /**
     * 启用网点
     * @param outletId 网点ID
     * @return 是否成功
     */
    boolean enableOutlet(Long outletId);

    /**
     * 禁用网点
     * @param outletId 网点ID
     * @return 是否成功
     */
    boolean disableOutlet(Long outletId);

    /**
     * 获取查询条件
     * @param outletQueryRequest 查询请求
     * @return 查询条件
     */
    QueryWrapper<Outlet> getQueryWrapper(OutletQueryRequest outletQueryRequest);

    /**
     * 获取网点VO列表
     * @param outletList 网点实体列表
     * @return 网点VO列表
     */
    List<OutletVO> getOutletVOList(List<Outlet> outletList);
}
