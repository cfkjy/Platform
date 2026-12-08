package com.jingshe.studyroom.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 接口文档配置，文档地址：/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studyRoomOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("静舍自习室预约平台 API")
                .description("共享自习室预约与会员管理系统接口文档")
                .version("1.0.0"));
    }
}
