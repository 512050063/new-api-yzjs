package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Vendor;
import com.newapi.yzjs.entity.dto.VendorDto;
import com.newapi.yzjs.entity.qo.VendorQo;
import com.newapi.yzjs.entity.vo.VendorVo;

import java.util.List;

public interface IVendorService extends IService<Vendor> {

    /**
     * 创建供应商
     *
     * @param vendorDto 供应商信息
     * @return 创建是否成功
     */
    boolean createVendor(VendorDto vendorDto);

    /**
     * 更新供应商
     *
     * @param vendorDto 供应商信息
     * @return 更新是否成功
     */
    boolean updateVendor(VendorDto vendorDto);

    /**
     * 根据ID获取供应商
     *
     * @param id 供应商ID
     * @return 供应商信息
     */
    VendorVo getVendorById(Long id);

    /**
     * 分页查询供应商列表
     *
     * @param vendorQo 查询条件
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 供应商列表
     */
    List<VendorVo> getVendorList(VendorQo vendorQo, int pageNum, int pageSize);

    /**
     * 统计供应商数量
     *
     * @param vendorQo 查询条件
     * @return 供应商数量
     */
    long countVendors(VendorQo vendorQo);

    /**
     * 删除供应商
     *
     * @param id 供应商ID
     * @return 是否成功
     */
    boolean deleteVendor(Long id);
}
