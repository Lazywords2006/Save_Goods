package com.zhoubian.dao;

import com.zhoubian.entity.Goods;
import com.zhoubian.entity.Order;
import com.zhoubian.entity.Settlement;
import com.zhoubian.entity.User;
import com.zhoubian.util.DbUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SettlementDao {
    public List<Settlement> findAll(Integer status) throws SQLException {
        StringBuilder sql = new StringBuilder("select s.*, g.title goods_title, o.order_no, "
                + "u.username seller_username, u.real_name seller_real_name "
                + "from settlement s "
                + "join goods g on s.goods_id = g.id "
                + "join orders o on s.order_id = o.id "
                + "join `user` u on s.seller_id = u.id ");
        if (status != null) {
            sql.append("where s.status = ? ");
        }
        sql.append("order by s.status asc, s.create_time desc, s.id desc");

        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (status != null) {
                ps.setInt(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Settlement> settlements = new ArrayList<>();
                while (rs.next()) {
                    settlements.add(mapSettlement(rs));
                }
                return settlements;
            }
        }
    }

    public void settle(int settlementId) throws SQLException {
        try (Connection conn = DbUtil.getConnection()) {
            try {
                conn.setAutoCommit(false);
                SettlementAmount amount = lockPendingSettlement(conn, settlementId);
                markSettled(conn, settlementId);
                addBalance(conn, amount.sellerId, amount.actual);
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private SettlementAmount lockPendingSettlement(Connection conn, int settlementId) throws SQLException {
        String sql = "select seller_id, actual, status from settlement where id = ? for update";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, settlementId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("结算记录不存在。");
                }
                if (rs.getInt("status") != 0) {
                    throw new IllegalArgumentException("该记录已经结算。");
                }
                SettlementAmount amount = new SettlementAmount();
                amount.sellerId = rs.getInt("seller_id");
                amount.actual = rs.getBigDecimal("actual");
                return amount;
            }
        }
    }

    private void markSettled(Connection conn, int settlementId) throws SQLException {
        String sql = "update settlement set status = 1, settle_time = now() where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, settlementId);
            ps.executeUpdate();
        }
    }

    private void addBalance(Connection conn, int sellerId, BigDecimal actual) throws SQLException {
        String sql = "update `user` set balance = balance + ? where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, actual);
            ps.setInt(2, sellerId);
            ps.executeUpdate();
        }
    }

    private Settlement mapSettlement(ResultSet rs) throws SQLException {
        Settlement settlement = new Settlement();
        settlement.setId(rs.getInt("id"));
        settlement.setAmount(rs.getBigDecimal("amount"));
        settlement.setCommission(rs.getBigDecimal("commission"));
        settlement.setActual(rs.getBigDecimal("actual"));
        settlement.setStatus(rs.getInt("status"));
        settlement.setCreateTime(rs.getTimestamp("create_time"));
        settlement.setSettleTime(rs.getTimestamp("settle_time"));

        Goods goods = new Goods();
        goods.setId(rs.getInt("goods_id"));
        goods.setTitle(rs.getString("goods_title"));
        settlement.setGoods(goods);

        Order order = new Order();
        order.setId(rs.getInt("order_id"));
        order.setOrderNo(rs.getString("order_no"));
        settlement.setOrder(order);

        User seller = new User();
        seller.setId(rs.getInt("seller_id"));
        seller.setUsername(rs.getString("seller_username"));
        seller.setRealName(rs.getString("seller_real_name"));
        settlement.setSeller(seller);
        return settlement;
    }

    private static class SettlementAmount {
        private int sellerId;
        private BigDecimal actual;
    }
}
