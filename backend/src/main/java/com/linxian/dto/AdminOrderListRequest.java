package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * B端-订单列表查询请求
 */
@Data
@Schema(description = "B端订单列表查询参数")
public class AdminOrderListRequest {

    @Schema(description = "关键词搜索（模糊匹配订单号 or 收货人）", example = "LX2026")
    private String keyword;

    @Schema(description = "收货人姓名（模糊匹配）", example = "张三")
    private String receiver;

    @Schema(description = "订单状态筛选（pending/paid/shipped/completed/cancelled/refunding/refunded，不传=全部）")
    private String status;

    @Schema(description = "配送方式筛选（delivery/pickup，不传=全部）")
    private String deliveryType;

    @Schema(description = "软删除筛选（0=正常订单 1=已删除订单，默认0）")
    private Integer deleted;

    @Schema(description = "页码（默认1）", example = "1")
    private Integer page;

    @Schema(description = "每页条数（默认20）", example = "20")
    private Integer size;

    public int getPage() {
        return page != null && page > 0 ? page : 1;
    }

    public int getSize() {
        return size != null && size > 0 ? size : 20;
    }
}
