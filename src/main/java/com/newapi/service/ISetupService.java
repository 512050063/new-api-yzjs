package com.newapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.entity.Setup;
import com.newapi.entity.dto.SetupDto;
import com.newapi.entity.qo.SetupQo;
import com.newapi.entity.vo.SetupVo;

import java.util.Map;

public interface ISetupService extends IService<Setup> {

    Map<String, Object> getSetupStatus();

    boolean completeSetup(SetupDto setupDto);

    boolean isSetupComplete();
}
