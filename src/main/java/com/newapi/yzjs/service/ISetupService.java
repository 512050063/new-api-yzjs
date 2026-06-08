package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Setup;
import com.newapi.yzjs.entity.dto.SetupDto;
import com.newapi.yzjs.entity.qo.SetupQo;
import com.newapi.yzjs.entity.vo.SetupVo;

import java.util.Map;

public interface ISetupService extends IService<Setup> {

    Map<String, Object> getSetupStatus();

    boolean completeSetup(SetupDto setupDto);

    boolean isSetupComplete();
}
