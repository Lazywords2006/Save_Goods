package com.zhoubian.service;

import com.zhoubian.dao.OrderDao;
import com.zhoubian.dao.UserDao;
import com.zhoubian.entity.Order;
import com.zhoubian.entity.User;
import com.zhoubian.util.DbUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

public class OrderService {
    private final OrderDao orderDao = new OrderDao();
    private final UserDao userDao = new UserDao();

    public String createOnlineOrder(int goodsId, User buyer) throws SQLException {
        if (buyer == null) {
            throw new IllegalArgumentException("请先登录后再下单。");
        }
        String orderNo = "ZB" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        try (Connection conn = DbUtil.getConnection()) {
            try {
                conn.setAutoCommit(false);
                GoodsSnapshot snapshot = lockOnSaleGoods(conn, goodsId);
                if (snapshot.sellerId == buyer.getId()) {
                    throw new IllegalArgumentException("不能购买自己发布的商品。");
                }
                int orderId = insertOnlineOrder(conn, orderNo, goodsId, buyer.getId(), snapshot.price);
                markGoodsSold(conn, goodsId);
                insertSettlement(conn, goodsId, orderId, snapshot.sellerId, snapshot.price, snapshot.commissionRate);
                conn.commit();
                return orderNo;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Order> listMyOrders(int buyerId) throws SQLException {
        return orderDao.findByBuyer(buyerId);
    }

    public List<Order> listAdminOrders(String channel, String pickupStatus) throws SQLException {
        return orderDao.findForAdmin(parseChannel(channel), parsePickupStatus(pickupStatus));
    }

    public String createOfflineOrder(String goodsId, String outImage, String outOcrText, User operator)
            throws SQLException {
        requireOperator(operator);
        String cleanOutImage = requireOutImage(outImage);
        User offlineGuest = userDao.findByUsername("offline_guest");
        if (offlineGuest == null) {
            throw new IllegalArgumentException("缺少线下散客账号 offline_guest，请先初始化数据库。");
        }
        int parsedGoodsId = parseId(goodsId, "商品不存在。");
        String orderNo = "OFF" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        try (Connection conn = DbUtil.getConnection()) {
            try {
                conn.setAutoCommit(false);
                GoodsSnapshot snapshot = lockOnSaleGoods(conn, parsedGoodsId);
                int orderId = insertOfflineOrder(conn, orderNo, parsedGoodsId, offlineGuest.getId(),
                        snapshot.price, cleanOutImage, trimToNull(outOcrText), operator.getId());
                markGoodsSold(conn, parsedGoodsId);
                insertSettlement(conn, parsedGoodsId, orderId, snapshot.sellerId,
                        snapshot.price, snapshot.commissionRate);
                conn.commit();
                return orderNo;
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void pickupOrder(String orderId, String outImage, String outOcrText, User operator) throws SQLException {
        requireOperator(operator);
        int parsedOrderId = parseId(orderId, "订单不存在。");
        String cleanOutImage = requireOutImage(outImage);
        try (Connection conn = DbUtil.getConnection()) {
            try {
                conn.setAutoCommit(false);
                lockOrderForPickup(conn, parsedOrderId);
                markOrderPickedUp(conn, parsedOrderId, cleanOutImage, trimToNull(outOcrText), operator.getId());
                conn.commit();
            } catch (RuntimeException | SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private GoodsSnapshot lockOnSaleGoods(Connection conn, int goodsId) throws SQLException {
        String sql = "select price, seller_id, commission_rate, status from goods where id = ? for update";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goodsId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("商品不存在。");
                }
                if (rs.getInt("status") != 1) {
                    throw new IllegalArgumentException("商品当前不可购买。");
                }
                GoodsSnapshot snapshot = new GoodsSnapshot();
                snapshot.price = rs.getBigDecimal("price");
                snapshot.sellerId = rs.getInt("seller_id");
                snapshot.commissionRate = rs.getBigDecimal("commission_rate");
                return snapshot;
            }
        }
    }

    private int insertOnlineOrder(Connection conn, String orderNo, int goodsId, int buyerId, BigDecimal amount)
            throws SQLException {
        String sql = "insert into orders(order_no, goods_id, buyer_id, amount, channel, pickup_status, status, pay_time) "
                + "values(?, ?, ?, ?, 'online', 0, 1, now())";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, orderNo);
            ps.setInt(2, goodsId);
            ps.setInt(3, buyerId);
            ps.setBigDecimal(4, amount);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("订单创建失败。");
    }

    private int insertOfflineOrder(Connection conn, String orderNo, int goodsId, int buyerId, BigDecimal amount,
                                   String outImage, String outOcrText, int operatorId) throws SQLException {
        String sql = "insert into orders(order_no, goods_id, buyer_id, amount, channel, pickup_status, "
                + "out_image, out_ocr_text, out_time, out_operator_id, status, pay_time) "
                + "values(?, ?, ?, ?, 'offline', 1, ?, ?, now(), ?, 1, now())";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, orderNo);
            ps.setInt(2, goodsId);
            ps.setInt(3, buyerId);
            ps.setBigDecimal(4, amount);
            ps.setString(5, outImage);
            ps.setString(6, outOcrText);
            ps.setInt(7, operatorId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("订单创建失败。");
    }

    private void markGoodsSold(Connection conn, int goodsId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("update goods set status = 2 where id = ?")) {
            ps.setInt(1, goodsId);
            ps.executeUpdate();
        }
    }

    private void lockOrderForPickup(Connection conn, int orderId) throws SQLException {
        String sql = "select status, pickup_status from orders where id = ? for update";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("订单不存在。");
                }
                if (rs.getInt("status") != 1) {
                    throw new IllegalArgumentException("订单未完成付款，不能出库。");
                }
                if (rs.getInt("pickup_status") == 1) {
                    throw new IllegalArgumentException("该订单已经核销出库。");
                }
            }
        }
    }

    private void markOrderPickedUp(Connection conn, int orderId, String outImage,
                                   String outOcrText, int operatorId) throws SQLException {
        String sql = "update orders set pickup_status = 1, out_image = ?, out_ocr_text = ?, "
                + "out_time = now(), out_operator_id = ? where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, outImage);
            ps.setString(2, outOcrText);
            ps.setInt(3, operatorId);
            ps.setInt(4, orderId);
            ps.executeUpdate();
        }
    }

    private void insertSettlement(Connection conn, int goodsId, int orderId, int sellerId,
                                  BigDecimal amount, BigDecimal commissionRate) throws SQLException {
        BigDecimal commission = amount.multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal actual = amount.subtract(commission).setScale(2, RoundingMode.HALF_UP);
        String sql = "insert into settlement(goods_id, order_id, seller_id, amount, commission, actual, status) "
                + "values(?, ?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, goodsId);
            ps.setInt(2, orderId);
            ps.setInt(3, sellerId);
            ps.setBigDecimal(4, amount);
            ps.setBigDecimal(5, commission);
            ps.setBigDecimal(6, actual);
            ps.executeUpdate();
        }
    }

    private String parseChannel(String channel) {
        if ("online".equals(channel) || "offline".equals(channel)) {
            return channel;
        }
        return null;
    }

    private Integer parsePickupStatus(String pickupStatus) {
        if ("pending".equals(pickupStatus)) {
            return 0;
        }
        if ("picked".equals(pickupStatus)) {
            return 1;
        }
        return null;
    }

    private int parseId(String value, String message) {
        try {
            int id = value == null ? 0 : Integer.parseInt(value.trim());
            if (id <= 0) {
                throw new IllegalArgumentException(message);
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(message);
        }
    }

    private void requireOperator(User operator) {
        if (operator == null || !operator.isAdmin()) {
            throw new IllegalArgumentException("需要管理员权限。");
        }
    }

    private String requireOutImage(String outImage) {
        String value = trimToNull(outImage);
        if (value == null) {
            throw new IllegalArgumentException("请填写出库照片文件名。");
        }
        return value;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private static class GoodsSnapshot {
        private BigDecimal price;
        private int sellerId;
        private BigDecimal commissionRate;
    }
}
