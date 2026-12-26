package com.etoak;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan(basePackages = "com.etoak.**.mapper")
public class CampusApplication {

    public static void main(String[] args) {
        //启动SpringBoot核心配置【自动配置】
        //检查pom.xml中的依赖所需的配置有没有提供很好
        //如果缺少配置，SpringBoot会给出提示
        System.out.println("============================================");
        System.out.println("   哈哈哈哈哈哈哈哈哈哈   ");
        System.out.println("============================================");
        SpringApplication.run(CampusApplication.class,args);
    }
}
