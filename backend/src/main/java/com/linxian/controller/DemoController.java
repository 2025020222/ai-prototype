package com.linxian.controller;

import com.linxian.common.Result;
import com.linxian.entity.DemoEntity;
import com.linxian.mapper.DemoMapper;
import com.linxian.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 连通性验证 Demo 接口
 * <p>
 * 用于验证 前端 -> Controller -> Mapper -> MySQL 全链路是否正常。
 * 各业务模块上线后可删除或替换。
 */
@Tag(name = "系统接口", description = "健康检查与连通性验证")
@RestController
@RequestMapping("/demo")
@RequiredArgsConstructor
public class DemoController {

    private final DemoMapper demoMapper;
    private final JwtUtil jwtUtil;

    @GetMapping("/token")
    public Result<Map<String, String>> getToken() {
        String token = jwtUtil.generateToken(1L, "13800138000");
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", "1");
        return Result.ok(result);
    }

    @Operation(
            summary = "全链路连通性验证",
            description = "从数据库查询 t_demo 表全量数据，验证 前端->后端->数据库 全链路是否正常。使用场景：项目启动后快速确认服务是否正常。"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "连通正常",
                    content = @Content(schema = @Schema(implementation = Result.class))),
            @ApiResponse(responseCode = "500", description = "数据库连接失败")
    })
    @GetMapping("/list")
    public Result<List<DemoEntity>> list() {
        List<DemoEntity> records = demoMapper.selectList(null);
        return Result.ok(records, "全链路连通验证通过", (long) records.size());
    }

    @Operation(
            summary = "根据 ID 查询单条记录",
            description = "通过主键 ID 精确查询一条 Demo 记录，用于验证单条数据读取链路。"
    )
    @GetMapping("/{id}")
    public Result<DemoEntity> getById(
            @Parameter(description = "记录主键 ID", required = true, example = "1")
            @PathVariable Long id) {
        DemoEntity record = demoMapper.selectById(id);
        if (record == null) {
            return Result.notFound();
        }
        return Result.ok(record);
    }

    @Operation(
            summary = "服务心跳检测",
            description = "轻量级心跳接口，不访问数据库，仅返回当前服务时间戳，用于负载均衡健康检查。"
    )
    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.ok("pong @ " + System.currentTimeMillis(), "服务运行中");
    }
}
