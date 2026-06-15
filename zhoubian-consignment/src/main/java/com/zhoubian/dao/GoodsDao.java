package com.zhoubian.dao;

import com.zhoubian.entity.Category;
import com.zhoubian.entity.Goods;
import com.zhoubian.entity.User;
import com.zhoubian.util.DbUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class GoodsDao {
    private static final String BASE_SELECT =
            "select g.*, c.name category_name, c.sort_order, "
                    + "u.username seller_username, u.real_name seller_real_name "
                    + "from goods g "
                    + "left join category c on g.category_id = c.id "
                    + "left join `user` u on g.seller_id = u.id ";

    public List<Goods> findOnSale(String keyword, int categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("where g.status = 1 ");
        List<Object> params = new ArrayList<>();
        if (categoryId > 0) {
            sql.append("and g.category_id = ? ");
            params.add(categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("and (g.title like ? or g.ip_name like ? or g.tag_name like ? "
                    + "or g.location like ? or g.description like ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("order by g.claim_time desc, g.id desc");
        return queryGoods(sql.toString(), params);
    }

    public List<Goods> findPending() throws SQLException {
        String sql = BASE_SELECT + "where g.status = 0 order by g.intake_time desc, g.id desc";
        return queryGoods(sql, new ArrayList<>());
    }

    public List<Goods> findBySeller(int sellerId) throws SQLException {
        String sql = BASE_SELECT + "where g.seller_id = ? order by g.id desc";
        List<Object> params = new ArrayList<>();
        params.add(sellerId);
        return queryGoods(sql, params);
    }

    public Goods findById(int id) throws SQLException {
        String sql = BASE_SELECT + "where g.id = ?";
        List<Object> params = new ArrayList<>();
        params.add(id);
        List<Goods> list = queryGoods(sql, params);
        return list.isEmpty() ? null : list.get(0);
    }

    public int addPending(Goods goods) throws SQLException {
        String sql = "insert into goods(title, tag_name, ip_name, category_id, price, commission_rate, "
                + "quality, description, image, location, status) values(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillGoodsForm(ps, goods, false);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean claim(int goodsId, int sellerId, Goods goods) throws SQLException {
        String sql = "update goods set title = ?, tag_name = ?, ip_name = ?, category_id = ?, price = ?, "
                + "commission_rate = ?, quality = ?, description = ?, image = ?, location = ?, "
                + "seller_id = ?, status = 1, claim_time = now() where id = ? and status = 0";
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillGoodsForm(ps, goods, true);
            ps.setInt(11, sellerId);
            ps.setInt(12, goodsId);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Goods> queryGoods(String sql, List<Object> params) throws SQLException {
        try (Connection conn = DbUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Goods> goodsList = new ArrayList<>();
                while (rs.next()) {
                    goodsList.add(mapGoods(rs));
                }
                return goodsList;
            }
        }
    }

    private void fillGoodsForm(PreparedStatement ps, Goods goods, boolean keepImage) throws SQLException {
        ps.setString(1, trimToNull(goods.getTitle()));
        ps.setString(2, trimToNull(goods.getTagName()));
        ps.setString(3, trimToNull(goods.getIpName()));
        if (goods.getCategory() == null || goods.getCategory().getId() <= 0) {
            ps.setNull(4, Types.INTEGER);
        } else {
            ps.setInt(4, goods.getCategory().getId());
        }
        if (goods.getPrice() == null) {
            ps.setNull(5, Types.DECIMAL);
        } else {
            ps.setBigDecimal(5, goods.getPrice());
        }
        ps.setBigDecimal(6, goods.getCommissionRate() == null ? new BigDecimal("0.10") : goods.getCommissionRate());
        ps.setString(7, trimToNull(goods.getQuality()));
        ps.setString(8, trimToNull(goods.getDescription()));
        ps.setString(9, keepImage ? trimToNull(goods.getImage()) : trimToNull(goods.getImage()));
        ps.setString(10, trimToNull(goods.getLocation()));
    }

    private Goods mapGoods(ResultSet rs) throws SQLException {
        Goods goods = new Goods();
        goods.setId(rs.getInt("id"));
        goods.setTitle(rs.getString("title"));
        goods.setTagName(rs.getString("tag_name"));
        goods.setIpName(rs.getString("ip_name"));
        goods.setPrice(rs.getBigDecimal("price"));
        goods.setCommissionRate(rs.getBigDecimal("commission_rate"));
        goods.setQuality(rs.getString("quality"));
        goods.setDescription(rs.getString("description"));
        goods.setImage(rs.getString("image"));
        goods.setLocation(rs.getString("location"));
        goods.setStatus(rs.getInt("status"));
        goods.setIntakeTime(rs.getTimestamp("intake_time"));
        goods.setClaimTime(rs.getTimestamp("claim_time"));

        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            Category category = new Category();
            category.setId(categoryId);
            category.setName(rs.getString("category_name"));
            category.setSortOrder(rs.getInt("sort_order"));
            goods.setCategory(category);
        }

        int sellerId = rs.getInt("seller_id");
        if (!rs.wasNull()) {
            User seller = new User();
            seller.setId(sellerId);
            seller.setUsername(rs.getString("seller_username"));
            seller.setRealName(rs.getString("seller_real_name"));
            goods.setSeller(seller);
        }
        return goods;
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
