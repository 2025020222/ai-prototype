package com.linxian.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.entity.OrderEntity;
import com.linxian.vo.AdminOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<OrderEntity> {

    /**
     * 查询用户订单列表（支持多状态筛选，逗号分隔，创建时间倒序）
     * <p>示例：statusList=["paid","shipped","completed"] → WHERE status IN ('paid','shipped','completed')
     */
    @Select("<script>" +
            "SELECT * FROM t_order WHERE user_id = #{userId}" +
            "<if test='statusList != null and statusList.size() > 0'> AND status IN " +
            "<foreach collection='statusList' item='s' open='(' separator=',' close=')'>#{s}</foreach>" +
            "</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    IPage<OrderEntity> selectUserOrders(Page<OrderEntity> page, @Param("userId") Long userId, @Param("statusList") List<String> statusList);

    /**
     * B端-订单列表查询（分页 + 多条件筛选 + LEFT JOIN t_user 获取用户名）
     */
    @Select("<script>" +
            "SELECT o.*, u.nickname AS userName " +
            "FROM t_order o " +
            "LEFT JOIN t_user u ON o.user_id = u.id " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'> AND (o.order_no LIKE CONCAT('%', #{keyword}, '%') OR o.receiver_name LIKE CONCAT('%', #{keyword}, '%')) </if>" +
            "<if test='receiver != null and receiver != \"\"'> AND o.receiver_name LIKE CONCAT('%', #{receiver}, '%') </if>" +
            "<if test='status != null and status != \"\"'> AND o.status = #{status} </if>" +
            "<if test='deliveryType != null and deliveryType != \"\"'> AND o.delivery_type = #{deliveryType} </if>" +
            "<if test='deleted != null'> AND o.deleted = #{deleted} </if>" +
            "<if test='deleted == null'> AND o.deleted = 0 </if>" +
            " ORDER BY o.create_time DESC" +
            "</script>")
    IPage<AdminOrderVO> selectAdminOrderPage(Page<?> page,
                                              @Param("keyword") String keyword,
                                              @Param("receiver") String receiver,
                                              @Param("status") String status,
                                              @Param("deliveryType") String deliveryType,
                                              @Param("deleted") Integer deleted);

    /**
     * B端-订单详情查询（LEFT JOIN t_user 获取用户昵称）
     */
    @Select("SELECT o.*, u.nickname AS userName " +
            "FROM t_order o " +
            "LEFT JOIN t_user u ON o.user_id = u.id " +
            "WHERE o.id = #{orderId}")
    AdminOrderVO selectAdminOrderDetail(@Param("orderId") Long orderId);

    /** 批量取消超时未支付的订单 */
    @Update("UPDATE t_order SET status = 'cancelled', cancel_time = NOW(), update_time = NOW() " +
            "WHERE status = 'pending' AND expire_time <= NOW()")
    int cancelExpiredOrders();

    /** 查询所有已超时的待支付订单完整信息（用于取消后释放库存） */
    @Select("SELECT * FROM t_order WHERE status = 'pending' AND expire_time <= NOW()")
    List<OrderEntity> selectExpiredOrders();
}
