package com.janathulfrathose.janathulfrathosemart.service;

import com.janathulfrathose.janathulfrathosemart.config.DaoFactory;

/** Central wiring point for the service layer (idiomless object graph). */
public final class ServiceFactory {

    private static final ServiceFactory INSTANCE = new ServiceFactory();

    private final UserService userService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final WishlistService wishlistService;
    private final SalesService salesService;
    private final AdminService adminService;

    private ServiceFactory() {
        userService = new UserService(DaoFactory.userDAO());
        productService = new ProductService(DaoFactory.productDAO());
        cartService = new CartService(DaoFactory.cartDAO(), DaoFactory.productDAO());
        orderService = new OrderService(DaoFactory.orderDAO(), DaoFactory.orderItemDAO(),
                DaoFactory.productDAO(), DaoFactory.cartDAO());
        reviewService = new ReviewService(DaoFactory.reviewDAO(), DaoFactory.orderItemDAO());
        wishlistService = new WishlistService(DaoFactory.wishlistDAO(), DaoFactory.productDAO());
        salesService = new SalesService(DaoFactory.productDAO(), DaoFactory.orderDAO(), DaoFactory.orderItemDAO());
        adminService = new AdminService(DaoFactory.userDAO(), DaoFactory.productDAO(),
                DaoFactory.orderDAO(), DaoFactory.reviewDAO());
    }

    public static ServiceFactory instance() {
        return INSTANCE;
    }

    public UserService userService() {
        return userService;
    }

    public ProductService productService() {
        return productService;
    }

    public CartService cartService() {
        return cartService;
    }

    public OrderService orderService() {
        return orderService;
    }

    public ReviewService reviewService() {
        return reviewService;
    }

    public WishlistService wishlistService() {
        return wishlistService;
    }

    public SalesService salesService() {
        return salesService;
    }

    public AdminService adminService() {
        return adminService;
    }
}