package com.ecommerce.Controller;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;

@RestController
@RequestMapping("/api/payment")
public class RazorpayController {
    
    @Autowired
    private RazorpayClient razorpayClient;
    
    @Value("${razorpay.key_id}")
    private String keyId;

    @PostMapping("/create-order")
    public Map<String, String> createOrder(@RequestBody Map<String, Integer> data) throws Exception {
        Map<String, String> response = new HashMap<>();
        try {
            int amount = data.get("amount");

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount); 
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "order_rcptid_" + System.currentTimeMillis());

            Order order = razorpayClient.orders.create(orderRequest);

            response.put("orderId", order.get("id"));
            response.put("amount", order.get("amount").toString());
            response.put("key", keyId);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("error", "Unable to create order: " + e.getMessage());
        }
        return response;
    }
}
