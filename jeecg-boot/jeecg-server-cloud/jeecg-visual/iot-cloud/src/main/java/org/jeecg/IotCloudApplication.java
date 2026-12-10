package org.jeecg;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "org.jeecg")
@MapperScan("org.jeecg.base.mapper")
public class IotCloudApplication {

    public static void main(String[] args) {
        SpringApplication.run(IotCloudApplication.class, args);
    }

}
