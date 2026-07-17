package com.linxian.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * Knife4j / Springdoc OpenAPI 配置
 * <p>
 * 提供三大 API 分组 + 项目级文档信息，适配邻鲜优选 C端/B端 双端架构。
 */
@Configuration
public class Knife4jConfig {

    private static final String API_DESC =
            "## 项目简介\n" +
            "邻鲜优选是社区生鲜拼团电商平台，覆盖商品浏览、下单支付、" +
            "自提核销/配送、后台商品与订单管理的完整闭环。\n\n" +
            "## 架构说明\n" +
            "| 端 | 前端 | API 分组 |\n" +
            "|----|------|----------|\n" +
            "| C 端 | H5 移动端 (:5173) | C端接口 |\n" +
            "| B 端 | 管理后台 (:5174) | B端接口 |\n" +
            "| 公共 | -- | 系统接口 |\n\n" +
            "## 认证方式（一期暂不启用）\n" +
            "后续使用 JWT Token，Header 中携带 `Authorization: Bearer <token>`\n\n" +
            "## 响应格式\n" +
            "所有接口统一返回：\n" +
            "```json\n" +
            "{ \"code\": 200, \"message\": \"操作成功\", \"data\": {}, \"count\": 100 }\n" +
            "```";

    @Bean
    public OpenAPI linXianOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("邻鲜优选 API 文档")
                        .description(API_DESC)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("邻鲜优选技术团队")
                                .url("https://github.com/linxian"))
                        .license(new License()
                                .name("内部使用")
                                .url("https://github.com/linxian/LICENSE")))
                .externalDocs(new ExternalDocumentation()
                        .description("项目 PRD 文档")
                        .url("/docs/prd"))
                .servers(Arrays.asList(
                        new Server().url("http://localhost:8080/api").description("本地开发环境"),
                        new Server().url("https://api.linxian.cn/api").description("生产环境（预留）")))
                .tags(Arrays.asList(
                        new Tag().name("C端-用户").description("消费者注册/登录/个人信息管理"),
                        new Tag().name("C端-商品").description("商品浏览、分类、详情--消费者端"),
                        new Tag().name("C端-订单").description("下单、支付、订单查询--消费者端"),
                        new Tag().name("B端-账号管理").description("管理员登录/修改密码/认证管理--管理后台"),
                        new Tag().name("B端-商品管理").description("商品上下架、分类维护--管理后台"),
                        new Tag().name("B端-订单管理").description("订单处理、核销、发货--管理后台"),
                        new Tag().name("系统接口").description("健康检查、连通性验证等公共接口")));
    }

    /** C端接口--消费者 H5/小程序使用的接口 */
    @Bean
    public GroupedOpenApi consumerApiGroup() {
        return GroupedOpenApi.builder()
                .group("C端接口")
                .displayName("C端接口（消费者）")
                .pathsToMatch("/demo/**", "/user/**")
                .pathsToExclude("/admin/**")
                .build();
    }

    /** B端接口--管理后台使用的接口 */
    @Bean
    public GroupedOpenApi adminApiGroup() {
        return GroupedOpenApi.builder()
                .group("B端接口")
                .displayName("B端接口（管理后台）")
                .pathsToMatch("/admin/**")
                .build();
    }

    /** 系统接口--Actuator 健康检查、通用工具等 */
    @Bean
    public GroupedOpenApi systemApiGroup() {
        return GroupedOpenApi.builder()
                .group("系统接口")
                .displayName("系统接口（健康检查 / 工具）")
                .pathsToMatch("/actuator/**")
                .build();
    }
}
