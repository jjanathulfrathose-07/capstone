package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.dao.OrderDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ReviewDAO;
import com.janathulfrathose.janathulfrathosemart.dao.UserDAO;
import com.janathulfrathose.janathulfrathosemart.model.Order;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.model.Review;
import com.janathulfrathose.janathulfrathosemart.model.User;
import com.janathulfrathose.janathulfrathosemart.model.UserRole;

import java.math.BigDecimal;
import java.util.List;

/** Platform-wide overview used by the admin dashboard. */
public class AdminService {

    private final UserDAO userDAO;
    private final ProductDAO productDAO;
    private final OrderDAO orderDAO;
    private final ReviewDAO reviewDAO;

    public AdminService(UserDAO userDAO, ProductDAO productDAO, OrderDAO orderDAO, ReviewDAO reviewDAO) {
        this.userDAO = userDAO;
        this.productDAO = productDAO;
        this.orderDAO = orderDAO;
        this.reviewDAO = reviewDAO;
    }

    public long totalUsers() {
        return userDAO.countAll();
    }

    public long buyers() {
        return userDAO.countByRole(UserRole.BUYER);
    }

    public long sellers() {
        return userDAO.countByRole(UserRole.SELLER);
    }

    public long totalProducts() {
        return productDAO.countAll();
    }

    public long totalOrders() {
        return orderDAO.countAll();
    }

    public BigDecimal totalRevenue() {
        return orderDAO.sumTotalRevenue();
    }

    public List<User> allUsers() {
        return userDAO.findAll();
    }

    public List<Product> allProducts() {
        return productDAO.findAll();
    }

    public List<Order> allOrders() {
        return orderDAO.findAll();
    }

    public List<Review> allReviews() {
        return reviewDAO.findAll();
    }
}