package com.linxian.controller;

import com.linxian.common.Result;
import com.linxian.service.HomeService;
import com.linxian.vo.HomeDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "C端-首页", description = "首页聚合数据")
@RestController
@RequestMapping("/home")
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @Operation(summary = "获取首页数据")
    @GetMapping("/index")
    public Result<HomeDataVO> index() {
        HomeDataVO data = homeService.getHomeData();
        return Result.ok(data);
    }
}
