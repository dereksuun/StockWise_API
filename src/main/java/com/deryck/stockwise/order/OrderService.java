package com.deryck.stockwise.order;

import com.deryck.stockwise.common.BusinessException;
import com.deryck.stockwise.order.dto.CreateOrderItemRequest;
import com.deryck.stockwise.order.dto.CreateOrderRequest;
import com.deryck.stockwise.order.dto.OrderResponse;
import com.deryck.stockwise.product.Product;
import com.deryck.stockwise.product.ProductService;
import com.deryck.stockwise.stock.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final StockService stockService;

    public OrderService(OrderRepository orderRepository, ProductService productService, StockService stockService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.stockService = stockService;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        OrderEntity order = new OrderEntity();
        order.setStatus(OrderStatus.CREATED);
        order.setTotal(BigDecimal.ZERO);
        order = orderRepository.save(order);

        BigDecimal total = BigDecimal.ZERO;
        for (CreateOrderItemRequest itemRequest : request.items()) {
            Product product = productService.requireActiveEntity(itemRequest.productId());
            stockService.removeStock(product.getId(), itemRequest.quantity(), "ORDER:" + order.getId());

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());
            order.addItem(item);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
        }

        order.setTotal(total);
        OrderEntity savedOrder = orderRepository.save(order);
        return OrderResponse.from(requireDetailedOrder(savedOrder.getId()));
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(Long id) {
        return OrderResponse.from(requireDetailedOrder(id));
    }

    @Transactional
    public OrderResponse pay(Long id) {
        OrderEntity order = requireDetailedOrder(id);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "ORDER_CANNOT_BE_PAID",
                    "Only CREATED orders can be paid"
            );
        }

        order.setStatus(OrderStatus.PAID);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancel(Long id) {
        OrderEntity order = requireDetailedOrder(id);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException(HttpStatus.CONFLICT, "ORDER_ALREADY_CANCELLED", "Order is already cancelled");
        }

        for (OrderItem item : order.getItems()) {
            stockService.addStock(item.getProduct().getId(), item.getQuantity(), "ORDER_CANCEL:" + order.getId());
        }

        order.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(orderRepository.save(order));
    }

    private OrderEntity requireDetailedOrder(Long id) {
        return orderRepository.findDetailedById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "Order not found"));
    }
}
