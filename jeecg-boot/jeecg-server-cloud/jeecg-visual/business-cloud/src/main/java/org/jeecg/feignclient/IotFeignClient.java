package org.jeecg.feignclient;

import org.jeecg.common.api.vo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "iot-cloud")
public interface IotFeignClient {
    @GetMapping("/base/bizIotDevice/list")
    Result<?> queryList();
}
