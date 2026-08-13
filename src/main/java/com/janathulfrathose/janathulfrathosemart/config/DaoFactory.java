package com.janathulfrathose.janathulfrathosemart.config;

import com.janathulfrathose.janathulfrathosemart.dao.CartDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderDAO;
import com.janathulfrathose.janathulfrathosemart.dao.OrderItemDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ProductDAO;
import com.janathulfrathose.janathulfrathosemart.dao.ReviewDAO;
import com.janathulfrathose.janathulfrathosemart.dao.UserDAO;
import com.janathulfrathose.janathulfrathosemart.dao.WishlistDAO;
import com.janathulfrathose.janathulfrathosemart.dao.impl.CartDAOImpl;
import com.janathulfrathose.janathulfrathosemart.dao.impl.OrderDAOImpl;
import com.janathulfrathose.janathulfrathosemart.dao.impl.OrderItemDAOImpl;
import com.janathulfrathose.janathulfrathosemart.dao.impl.ProductDAOImpl;
import com.janathulfrathose.janathulfrathosemart.dao.impl.ReviewDAOImpl;
import com.janathulfrathose.janathulfrathosemart.dao.impl.UserDAOImpl;
import com.janathulfrathose.janathulfrathosemart.dao.impl.WishlistDAOImpl;

/**
 * Factory + Singleton: builds and hands out the concrete DAO implementations,
 * all sharing the application-wide DataSource. Services depend on the DAO
 * interfaces, so tests can substitute mocks freely.
 */
public final class DaoFactory {

    private static final UserDAO USER_DAO = new UserDAOImpl(HikariDataSourceProvider.get());
    private static final ProductDAO PRODUCT_DAO = new ProductDAOImpl(HikariDataSourceProvider.get());
    private static final CartDAO CART_DAO = new CartDAOImpl(HikariDataSourceProvider.get());
    private static final OrderDAO ORDER_DAO = new OrderDAOImpl(HikariDataSourceProvider.get());
    private static final OrderItemDAO ORDER_ITEM_DAO = new OrderItemDAOImpl(HikariDataSourceProvider.get());
    private static final ReviewDAO REVIEW_DAO = new ReviewDAOImpl(HikariDataSourceProvider.get());
    private static final WishlistDAO WISHLIST_DAO = new WishlistDAOImpl(HikariDataSourceProvider.get());

    private DaoFactory() {
    }

    public static UserDAO userDAO() {
        return USER_DAO;
    }

    public static ProductDAO productDAO() {
        return PRODUCT_DAO;
    }

    public static CartDAO cartDAO() {
        return CART_DAO;
    }

    public static OrderDAO orderDAO() {
        return ORDER_DAO;
    }

    public static OrderItemDAO orderItemDAO() {
        return ORDER_ITEM_DAO;
    }

    public static ReviewDAO reviewDAO() {
        return REVIEW_DAO;
    }

    public static WishlistDAO wishlistDAO() {
        return WISHLIST_DAO;
    }
}