package org.jeecg.base.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.feignclient.IotFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/biz/test")
public class TestController {
    @Autowired
    private IotFeignClient iotFeignClient;
    
    @GetMapping("/helloWorld")
    public Result<?> helloWorld() {
        Result<?> result = iotFeignClient.queryList();
        return Result.OK(result.getResult());
    }
}
