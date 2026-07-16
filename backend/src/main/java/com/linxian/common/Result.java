package com.linxian.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应结果包装类
 * <p>
 * 所有接口统一使用此类返回，结构为 { code, message, data, count }，
 * 便于 Swagger 文档展示和前端统一处理。
 *
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一响应结果")
public class Result<T> {

    @Schema(description = "业务状态码：200 成功，其他为异常", example = "200")
    private int code;

    @Schema(description = "提示信息", example = "操作成功")
    private String message;

    @Schema(description = "响应数据体")
    private T data;

    @Schema(description = "数据总条数（列表查询接口使用）", example = "100")
    private Long count;

    // ==================== 成功快捷方法 ====================

    public static <T> Result<T> ok() {
        return new Result<>(200, "操作成功", null, null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "操作成功", data, null);
    }

    public static <T> Result<T> ok(T data, String message) {
        return new Result<>(200, message, data, null);
    }

    public static <T> Result<T> ok(T data, Long count) {
        return new Result<>(200, "操作成功", data, count);
    }

    public static <T> Result<T> ok(T data, String message, Long count) {
        return new Result<>(200, message, data, count);
    }

    // ==================== 失败快捷方法 ====================

    public static <T> Result<T> fail(String message) {
        return new Result<>(500, message, null, null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null, null);
    }

    public static <T> Result<T> fail(int code, String message, T data) {
        return new Result<>(code, message, data, null);
    }

    // ==================== 业务语义方法 ====================

    /** 未授权 */
    public static <T> Result<T> unauthorized() {
        return new Result<>(401, "请先登录", null, null);
    }

    /** 无权限 */
    public static <T> Result<T> forbidden() {
        return new Result<>(403, "权限不足", null, null);
    }

    /** 资源不存在 */
    public static <T> Result<T> notFound() {
        return new Result<>(404, "资源不存在", null, null);
    }

    /** 参数校验失败 */
    public static <T> Result<T> badRequest(String message) {
        return new Result<>(400, message, null, null);
    }
}
