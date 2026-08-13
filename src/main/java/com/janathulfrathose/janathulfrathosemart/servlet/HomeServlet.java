package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.model.Category;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.service.ProductService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.util.Pagination;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * The storefront: browse/search products with category filter and paging.
 * Everything is GET so URLs stay shareable.
 */
@WebServlet({"/home", "/shop"})
public class HomeServlet extends BaseServlet {

    private final ProductService productService = ServiceFactory.instance().productService();
    private final ProductAssembler assembler = new ProductAssembler(ServiceFactory.instance().reviewService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String keyword = request.getParameter("q");
        String category = request.getParameter("category");
        int page = Pagination.page(request.getParameter("page"));
        int pageSize = Pagination.DEFAULT_PAGE_SIZE;

        List<Product> products = productService.browse(keyword, category, Pagination.offset(page, pageSize), pageSize);
        long total = productService.countFor(keyword, category);
        List<ProductResponseDTO> items = assembler.assembleAll(products);

        request.setAttribute("products", items);
        request.setAttribute("total", total);
        request.setAttribute("page", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalPages", Pagination.totalPages(total, pageSize));
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedCategory", category);
        request.setAttribute("categories", Category.ALL);

        forward(VIEW + "/shop/home.jsp", request, response);
    }
}