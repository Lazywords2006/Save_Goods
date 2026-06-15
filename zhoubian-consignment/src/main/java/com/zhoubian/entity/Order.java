package com.zhoubian.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Order {
    private int id;
    private String orderNo;
    private Goods goods;
    private User buyer;
    private BigDecimal amount;
    private String channel;
    private int pickupStatus;
    private String outImage;
    private String outOcrText;
    private Timestamp outTime;
    private User outOperator;
    private int status;
    private Timestamp createTime;
    private Timestamp payTime;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Goods getGoods() {
        return goods;
    }

    public void setGoods(Goods goods) {
        this.goods = goods;
    }

    public User getBuyer() {
        return buyer;
    }

    public void setBuyer(User buyer) {
        this.buyer = buyer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public int getPickupStatus() {
        return pickupStatus;
    }

    public void setPickupStatus(int pickupStatus) {
        this.pickupStatus = pickupStatus;
    }

    public String getOutImage() {
        return outImage;
    }

    public void setOutImage(String outImage) {
        this.outImage = outImage;
    }

    public String getOutOcrText() {
        return outOcrText;
    }

    public void setOutOcrText(String outOcrText) {
        this.outOcrText = outOcrText;
    }

    public Timestamp getOutTime() {
        return outTime;
    }

    public void setOutTime(Timestamp outTime) {
        this.outTime = outTime;
    }

    public User getOutOperator() {
        return outOperator;
    }

    public void setOutOperator(User outOperator) {
        this.outOperator = outOperator;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getPayTime() {
        return payTime;
    }

    public void setPayTime(Timestamp payTime) {
        this.payTime = payTime;
    }

    public String getStatusText() {
        switch (status) {
            case 0:
                return "待付款";
            case 1:
                return "已完成";
            case 2:
                return "已取消";
            default:
                return "未知";
        }
    }

    public String getPickupStatusText() {
        return pickupStatus == 1 ? "已出库取货" : "待取货";
    }

    public String getChannelText() {
        return "offline".equals(channel) ? "线下" : "线上";
    }
}
