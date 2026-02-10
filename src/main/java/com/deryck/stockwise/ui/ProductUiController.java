package com.deryck.stockwise.ui;

import com.deryck.stockwise.common.BusinessException;
import com.deryck.stockwise.product.ProductService;
import com.deryck.stockwise.product.dto.CreateProductRequest;
import com.deryck.stockwise.product.dto.ProductResponse;
import com.deryck.stockwise.ui.dto.ProductForm;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/ui/products")
public class ProductUiController {

    private final ProductService productService;

    public ProductUiController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        int currentPage = Math.max(page, 0);
        int pageSize = Math.clamp(size, 5, 50);

        Pageable pageable = PageRequest.of(currentPage, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductResponse> productsPage = productService.list(query, pageable);

        model.addAttribute("products", productsPage.getContent());
        model.addAttribute("query", query == null ? "" : query.trim());
        model.addAttribute("currentPage", productsPage.getNumber());
        model.addAttribute("size", productsPage.getSize());
        model.addAttribute("totalPages", productsPage.getTotalPages());
        model.addAttribute("hasPrevious", productsPage.hasPrevious());
        model.addAttribute("hasNext", productsPage.hasNext());

        return "ui/products";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ProductForm());
        }
        return "ui/product-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ProductForm form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "ui/product-form";
        }

        try {
            productService.create(new CreateProductRequest(form.getSku(), form.getName(), form.getPrice()));
        } catch (BusinessException ex) {
            bindingResult.reject("createProduct", ex.getMessage());
            return "ui/product-form";
        }

        return "redirect:/ui/products";
    }
}
