package com.janathulfrathose.janathulfrathosemart.servlet;

import com.janathulfrathose.janathulfrathosemart.dto.ApiResponse;
import com.janathulfrathose.janathulfrathosemart.dto.ProductResponseDTO;
import com.janathulfrathose.janathulfrathosemart.exception.AppException;
import com.janathulfrathose.janathulfrathosemart.model.Product;
import com.janathulfrathose.janathulfrathosemart.service.ProductService;
import com.janathulfrathose.janathulfrathosemart.service.ServiceFactory;
import com.janathulfrathose.janathulfrathosemart.util.JsonUtil;
import com.janathulfrathose.janathulfrathosemart.util.Pagination;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Public product catalogue API. */
@WebServlet("/api/v1/products")
public class ApiProductServlet extends BaseServlet {

    private final ProductService productService = ServiceFactory.instance().productService();
    private final ProductAssembler assembler = new ProductAssembler(ServiceFactory.instance().reviewService());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam != null && !idParam.isBlank()) {
                Product product = productService.findById(Long.parseLong(idParam));
                jsonOk(response, assembler.assemble(product));
                return;
            }

            String keyword = request.getParameter("q");
            String category = request.getParameter("category");
            if (category != null && category.isBlank()) {
                category = null;
            }
            int page = Pagination.page(request.getParameter("page"));
            int pageSize = Pagination.pageSize(request.getParameter("pageSize"));
            List<ProductResponseDTO> products = assembler.assembleAll(
                    productService.browse(keyword, category, Pagination.offset(page, pageSize), pageSize));
            long total = productService.countFor(keyword, category);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("products", products);
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);
            data.put("totalPages", Pagination.totalPages(total, pageSize));
            jsonOk(response, data);
        } catch (NumberFormatException e) {
            jsonBadRequest(response, "VALIDATION_ERROR", "Invalid id or page parameter.");
        } catch (AppException e) {
            jsonError(response, e);
        }
    }
}