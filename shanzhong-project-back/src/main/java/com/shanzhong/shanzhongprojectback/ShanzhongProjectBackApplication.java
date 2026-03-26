package com.shanzhong.shanzhongprojectback;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@MapperScan("com.shanzhong.shanzhongprojectback.mapper")
@EnableAspectJAutoProxy(exposeProxy = true)
public class ShanzhongProjectBackApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShanzhongProjectBackApplication.class, args);
    }

}
