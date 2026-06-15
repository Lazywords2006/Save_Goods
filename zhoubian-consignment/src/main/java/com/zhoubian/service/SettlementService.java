package com.zhoubian.service;

import com.zhoubian.dao.SettlementDao;
import com.zhoubian.entity.Settlement;

import java.sql.SQLException;
import java.util.List;

public class SettlementService {
    private final SettlementDao settlementDao = new SettlementDao();

    public List<Settlement> listSettlements(String status) throws SQLException {
        return settlementDao.findAll(parseStatus(status));
    }

    public void settle(String id) throws SQLException {
        int settlementId = parseId(id);
        settlementDao.settle(settlementId);
    }

    private Integer parseStatus(String status) {
        if (status == null || status.trim().isEmpty() || "all".equals(status)) {
            return null;
        }
        if ("pending".equals(status)) {
            return 0;
        }
        if ("settled".equals(status)) {
            return 1;
        }
        return null;
    }

    private int parseId(String value) {
        try {
            int id = value == null ? 0 : Integer.parseInt(value.trim());
            if (id <= 0) {
                throw new IllegalArgumentException("结算记录不存在。");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("结算记录不存在。");
        }
    }
}
