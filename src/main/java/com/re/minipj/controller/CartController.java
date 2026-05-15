package com.re.minipj.controller;

import com.re.minipj.dto.CheckoutForm;
import com.re.minipj.exception.InsufficientStockException;
import com.re.minipj.service.CartService;
import com.re.minipj.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CartController {
    private final CartService cartService;
    private final OrderService orderService;

    public CartController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("total", cartService.getTotal(cartService.getCart(session)));
        return "client/cart";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity, HttpSession session) {
        cartService.addToCart(productId, quantity, session);
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam Long productId, @RequestParam int quantity, HttpSession session) {
        cartService.updateQuantity(productId, quantity, session);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("total", cartService.getTotal(cartService.getCart(session)));
        model.addAttribute("checkoutForm", new CheckoutForm());
        return "client/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(
            @Valid @ModelAttribute CheckoutForm checkoutForm,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cartService.getCart(session));
            model.addAttribute("total", cartService.getTotal(cartService.getCart(session)));
            return "client/checkout";
        }
        try {
            orderService.checkout(checkoutForm, cartService.getCart(session));
            cartService.clear(session);
            redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công");
            return "redirect:/products";
        } catch (InsufficientStockException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cart";
        }
    }
}
