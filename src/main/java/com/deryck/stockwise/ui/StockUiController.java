package com.deryck.stockwise.ui;

import com.deryck.stockwise.common.BusinessException;
import com.deryck.stockwise.product.ProductService;
import com.deryck.stockwise.product.dto.ProductResponse;
import com.deryck.stockwise.stock.StockService;
import com.deryck.stockwise.stock.dto.StockInRequest;
import com.deryck.stockwise.stock.dto.StockMovementResponse;
import com.deryck.stockwise.stock.dto.StockOutRequest;
import com.deryck.stockwise.ui.dto.StockMovementForm;
import jakarta.validation.Valid;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/ui/stock")
public class StockUiController {

    private final ProductService productService;
    private final StockService stockService;

    public StockUiController(ProductService productService, StockService stockService) {
        this.productService = productService;
        this.stockService = stockService;
    }

    @GetMapping
    public String page(@RequestParam(required = false) Long productId, Model model) {
        populatePage(model, productId);
        return "ui/stock";
    }

    @PostMapping("/in")
    public String stockIn(
            @Valid @ModelAttribute("inForm") StockMovementForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populatePage(model, form.getProductId());
            return "ui/stock";
        }

        try {
            stockService.addStock(new StockInRequest(form.getProductId(), form.getQuantity(), form.getReason()));
        } catch (BusinessException ex) {
            bindingResult.reject("stockIn", ex.getMessage());
            populatePage(model, form.getProductId());
            return "ui/stock";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Entrada registrada com sucesso.");
        return "redirect:/ui/stock?productId=" + form.getProductId();
    }

    @PostMapping("/out")
    public String stockOut(
            @Valid @ModelAttribute("outForm") StockMovementForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populatePage(model, form.getProductId());
            return "ui/stock";
        }

        try {
            stockService.removeStock(new StockOutRequest(form.getProductId(), form.getQuantity(), form.getReason()));
        } catch (BusinessException ex) {
            bindingResult.reject("stockOut", ex.getMessage());
            populatePage(model, form.getProductId());
            return "ui/stock";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Saida registrada com sucesso.");
        return "redirect:/ui/stock?productId=" + form.getProductId();
    }

    private void populatePage(Model model, Long requestedProductId) {
        List<ProductResponse> products = productService.listActive();
        model.addAttribute("products", products);

        Long selectedProductId = resolveSelectedProductId(requestedProductId, products);
        model.addAttribute("selectedProductId", selectedProductId);

        if (!model.containsAttribute("inForm")) {
            StockMovementForm inForm = new StockMovementForm();
            inForm.setProductId(selectedProductId);
            model.addAttribute("inForm", inForm);
        }

        if (!model.containsAttribute("outForm")) {
            StockMovementForm outForm = new StockMovementForm();
            outForm.setProductId(selectedProductId);
            model.addAttribute("outForm", outForm);
        }

        if (selectedProductId == null) {
            model.addAttribute("balance", null);
            model.addAttribute("movements", List.<StockMovementResponse>of());
            return;
        }

        try {
            model.addAttribute("balance", stockService.getBalance(selectedProductId).balance());
            Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
            model.addAttribute("movements", stockService.listMovements(selectedProductId, pageable).getContent());
        } catch (BusinessException ex) {
            model.addAttribute("stockLookupError", ex.getMessage());
            model.addAttribute("balance", null);
            model.addAttribute("movements", List.<StockMovementResponse>of());
        }
    }

    private Long resolveSelectedProductId(Long requestedProductId, List<ProductResponse> products) {
        if (products.isEmpty()) {
            return null;
        }

        if (requestedProductId != null) {
            boolean productExists = products.stream().anyMatch(product -> product.id().equals(requestedProductId));
            if (productExists) {
                return requestedProductId;
            }
        }

        return products.getFirst().id();
    }
}
