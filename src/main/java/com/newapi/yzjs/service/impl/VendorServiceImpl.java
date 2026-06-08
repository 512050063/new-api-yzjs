package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.entity.Vendor;
import com.newapi.yzjs.entity.dto.VendorDto;
import com.newapi.yzjs.entity.qo.VendorQo;
import com.newapi.yzjs.entity.vo.VendorVo;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.VendorMapper;
import com.newapi.yzjs.service.IVendorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VendorServiceImpl extends ServiceImpl<VendorMapper, Vendor> implements IVendorService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createVendor(VendorDto vendorDto) {
        // 检查供应商名称是否已存在
        LambdaQueryWrapper<Vendor> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vendor::getName, vendorDto.getName());
        if (this.count(wrapper) > 0) {
            throw new BusinessException("供应商名称已存在");
        }

        Vendor vendor = new Vendor();
        BeanUtils.copyProperties(vendorDto, vendor);
        return this.save(vendor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateVendor(VendorDto vendorDto) {
        Vendor vendor = this.getById(vendorDto.getId());
        if (vendor == null) {
            throw new BusinessException("供应商不存在");
        }

        // 如果修改名称，检查是否与其他供应商冲突
        if (!vendor.getName().equals(vendorDto.getName())) {
            LambdaQueryWrapper<Vendor> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Vendor::getName, vendorDto.getName());
            wrapper.ne(Vendor::getId, vendorDto.getId());
            if (this.count(wrapper) > 0) {
                throw new BusinessException("供应商名称已存在");
            }
        }

        BeanUtils.copyProperties(vendorDto, vendor);
        return this.updateById(vendor);
    }

    @Override
    public VendorVo getVendorById(Long id) {
        Vendor vendor = this.getById(id);
        if (vendor == null) {
            throw new BusinessException("供应商不存在");
        }
        return convertToVo(vendor);
    }

    @Override
    public List<VendorVo> getVendorList(VendorQo vendorQo, int pageNum, int pageSize) {
        Page<Vendor> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Vendor> wrapper = buildQueryWrapper(vendorQo);
        wrapper.orderByDesc(Vendor::getId);

        Page<Vendor> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countVendors(VendorQo vendorQo) {
        LambdaQueryWrapper<Vendor> wrapper = buildQueryWrapper(vendorQo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteVendor(Long id) {
        Vendor vendor = this.getById(id);
        if (vendor == null) {
            throw new BusinessException("供应商不存在");
        }
        return this.removeById(id);
    }

    private LambdaQueryWrapper<Vendor> buildQueryWrapper(VendorQo vendorQo) {
        LambdaQueryWrapper<Vendor> wrapper = new LambdaQueryWrapper<>();

        if (vendorQo.getId() != null) {
            wrapper.eq(Vendor::getId, vendorQo.getId());
        }
        if (StringUtils.hasText(vendorQo.getName())) {
            wrapper.like(Vendor::getName, vendorQo.getName());
        }
        if (vendorQo.getStatus() != null) {
            wrapper.eq(Vendor::getStatus, vendorQo.getStatus());
        }

        return wrapper;
    }

    private VendorVo convertToVo(Vendor vendor) {
        VendorVo vo = new VendorVo();
        BeanUtils.copyProperties(vendor, vo);
        return vo;
    }
}
