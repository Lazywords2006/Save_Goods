package com.zhoubian.dao;

import com.zhoubian.entity.Goods;
import com.zhoubian.entity.Order;
import com.zhoubian.entity.User;
import com.zhoubian.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDao {
    public List<Order> findByBuyer(int buyerId) throws SQLException {
        String sql = "select o.*, g.title, g.image, g.location from orders o "
                + "join goods g on o.goods_id = g.id "
                + "where o.buyer_id = ? order by o.create_time desc, o.id desc";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, buyerId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
                return orders;
            }
        }
    }

    public List<Order> findForAdmin(String channel, Integer pickupStatus) throws SQLException {
        StringBuilder sql = new StringBuilder("select o.*, "
                + "g.title goods_title, g.image goods_image, g.location goods_location, "
                + "g.tag_name goods_tag_name, g.ip_name goods_ip_name, "
                + "b.username buyer_username, b.real_name buyer_real_name, "
                + "op.username operator_username, op.real_name operator_real_name "
                + "from orders o "
                + "join goods g on o.goods_id = g.id "
                + "join `user` b on o.buyer_id = b.id "
                + "left join `user` op on o.out_operator_id = op.id "
                + "where 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (channel != null) {
            sql.append("and o.channel = ? ");
            params.add(channel);
        }
        if (pickupStatus != null) {
            sql.append("and o.pickup_status = ? ");
            params.add(pickupStatus);
        }
        sql.append("order by o.create_time desc, o.id desc");

        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Order> orders = new ArrayList<>();
                while (rs.next()) {
                    orders.add(mapAdminOrder(rs));
                }
                return orders;
            }
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setOrderNo(rs.getString("order_no"));
        order.setAmount(rs.getBigDecimal("amount"));
        order.setChannel(rs.getString("channel"));
        order.setPickupStatus(rs.getInt("pickup_status"));
        order.setOutImage(rs.getString("out_image"));
        order.setOutOcrText(rs.getString("out_ocr_text"));
        order.setOutTime(rs.getTimestamp("out_time"));
        order.setStatus(rs.getInt("status"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setPayTime(rs.getTimestamp("pay_time"));

        Goods goods = new Goods();
        goods.setId(rs.getInt("goods_id"));
        goods.setTitle(rs.getString("title"));
        goods.setImage(rs.getString("image"));
        goods.setLocation(rs.getString("location"));
        order.setGoods(goods);
        return order;
    }

    private Order mapAdminOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setOrderNo(rs.getString("order_no"));
        order.setAmount(rs.getBigDecimal("amount"));
        order.setChannel(rs.getString("channel"));
        order.setPickupStatus(rs.getInt("pickup_status"));
        order.setOutImage(rs.getString("out_image"));
        order.setOutOcrText(rs.getString("out_ocr_text"));
        order.setOutTime(rs.getTimestamp("out_time"));
        order.setStatus(rs.getInt("status"));
        order.setCreateTime(rs.getTimestamp("create_time"));
        order.setPayTime(rs.getTimestamp("pay_time"));

        Goods goods = new Goods();
        goods.setId(rs.getInt("goods_id"));
        goods.setTitle(rs.getString("goods_title"));
        goods.setImage(rs.getString("goods_image"));
        goods.setLocation(rs.getString("goods_location"));
        goods.setTagName(rs.getString("goods_tag_name"));
        goods.setIpName(rs.getString("goods_ip_name"));
        order.setGoods(goods);

        User buyer = new User();
        buyer.setId(rs.getInt("buyer_id"));
        buyer.setUsername(rs.getString("buyer_username"));
        buyer.setRealName(rs.getString("buyer_real_name"));
        order.setBuyer(buyer);

        int operatorId = rs.getInt("out_operator_id");
        if (!rs.wasNull()) {
            User operator = new User();
            operator.setId(operatorId);
            operator.setUsername(rs.getString("operator_username"));
            operator.setRealName(rs.getString("operator_real_name"));
            order.setOutOperator(operator);
        }
        return order;
    }
}
