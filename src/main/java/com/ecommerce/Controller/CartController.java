package com.ecommerce.Controller;

import com.ecommerce.model.CartItem;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Controller
public class CartController {

    private static final String CART_SESSION_KEY = "cart";
    private static final String FAVORITES_SESSION_KEY = "favorites";

    private List<CartItem> getCart(HttpSession session) {
        Object obj = session.getAttribute(CART_SESSION_KEY);
        if (obj instanceof List) {
            List<?> raw = (List<?>) obj;
            List<CartItem> typed = new ArrayList<>();
            for (Object o : raw) {
                if (o instanceof CartItem) {
                    typed.add((CartItem) o);
                }
            }
            // replace the session attribute with a typed list to avoid future issues
            session.setAttribute(CART_SESSION_KEY, typed);
            return typed;
        }
        List<CartItem> cart = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }

    /**
     * Safely retrieves the favorites set from session, creating if necessary.
     */
    @SuppressWarnings("unchecked")
    private Set<Long> getFavorites(HttpSession session) {
        Object obj = session.getAttribute(FAVORITES_SESSION_KEY);
        if (obj instanceof Set) {
            return (Set<Long>) obj;
        }
        Set<Long> favorites = new HashSet<>();
        session.setAttribute(FAVORITES_SESSION_KEY, favorites);
        return favorites;
    }

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        List<CartItem> cart = getCart(session);
        Set<Long> favorites = getFavorites(session);

        double subtotal = cart.stream().mapToDouble(CartItem::getTotal).sum();
        double shipping = subtotal > 75 ? 0 : 5.99;
        double total = subtotal + shipping;

        model.addAttribute("cart", cart);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("shipping", shipping);
        model.addAttribute("total", total);
        model.addAttribute("favorites", favorites);

        return "cart";
    }

    @GetMapping("/cart/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam String name,
            @RequestParam double price,
            HttpSession session) {
        List<CartItem> cart = getCart(session);

        // If already in cart, increment quantity
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(item.getQuantity() + 1);
                return "redirect:/cart";
            }
        }

        CartItem newItem = new CartItem(productId, name, price, 1);
        cart.add(newItem);
        session.setAttribute(CART_SESSION_KEY, cart);
        return "redirect:/cart";
    }

    @GetMapping("/favorites/add")
    public String addFavorite(@RequestParam Long productId, HttpSession session) {
        Set<Long> favorites = getFavorites(session);
        favorites.add(productId);
        session.setAttribute(FAVORITES_SESSION_KEY, favorites);
        return "redirect:/cart";
    }

    @GetMapping("/favorites/remove")
    public String removeFavorite(@RequestParam Long productId, HttpSession session) {
        Set<Long> favorites = getFavorites(session);
        favorites.remove(productId);
        session.setAttribute(FAVORITES_SESSION_KEY, favorites);
        return "redirect:/cart";
    }

    @GetMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId, HttpSession session) {
        List<CartItem> cart = getCart(session);
        if (cart != null) {
            Iterator<CartItem> it = cart.iterator();
            while (it.hasNext()) {
                CartItem item = it.next();
                if (item.getProductId().equals(productId)) {
                    it.remove();
                    break;
                }
            }
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long productId, @RequestParam int qty, HttpSession session) {
        List<CartItem> cart = getCart(session);
        if (cart != null) {
            for (CartItem item : cart) {
                if (item.getProductId().equals(productId)) {
                    item.setQuantity(Math.max(1, qty));
                    break;
                }
            }
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return "redirect:/cart";
    }
}
