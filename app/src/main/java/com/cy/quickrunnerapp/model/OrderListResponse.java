package com.cy.quickrunnerapp.model;

import java.util.List;

public class OrderListResponse {
    private Integer page;         // 当前页码
    private Integer size;         // 每页条数
    private Integer totalPages;   // 总页数
    private Long totalRecords;    // 总记录数
    private List<OrderDetailResponse> orders;  // 订单详情列表

    // Getters and Setters
    public Integer getPage() {
        return page;
    }
    public void setPage(Integer page) {
        this.page = page;
    }
    public Integer getSize() {
        return size;
    }
    public void setSize(Integer size) {
        this.size = size;
    }
    public Integer getTotalPages() {
        return totalPages;
    }
    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }
    public Long getTotalRecords() {
        return totalRecords;
    }
    public void setTotalRecords(Long totalRecords) {
        this.totalRecords = totalRecords;
    }
    public List<OrderDetailResponse> getOrders() {
        return orders;
    }
    public void setOrders(List<OrderDetailResponse> orders) {
        this.orders = orders;
    }
}
