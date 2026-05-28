package com.newapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.entity.Checkin;
import com.newapi.entity.dto.CheckinDto;
import com.newapi.entity.qo.CheckinQo;
import com.newapi.entity.vo.CheckinVo;

import java.util.List;
import java.util.Map;

public interface ICheckinService extends IService<Checkin> {

    Map<String, Object> getCheckinStatus(Long userId, String month);

    CheckinVo doCheckin(Long userId);

    List<CheckinVo> getUserCheckinHistory(Long userId, String month, int pageNum, int pageSize);

    long countUserCheckinHistory(Long userId, String month);
}
