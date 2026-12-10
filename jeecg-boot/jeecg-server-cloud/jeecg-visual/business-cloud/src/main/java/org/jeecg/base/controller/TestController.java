package org.jeecg.base.controller;

import org.jeecg.common.api.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/biz/test")
public class TestController {
    @GetMapping("/helloWorld")
    public Result<?> helloWorld() {
        return Result.OK("1111");
    }
}
