package carrito.carrito.controller;

import carrito.carrito.model.CartItem;
import carrito.carrito.model.OrderRequest;
import carrito.carrito.strategy.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CheckoutController {

    // =========================================================================
    // 1. COMPATIBLE CON TU POSTMAN (SÓLO ENTIENDE JSON)
    // =========================================================================
    @PostMapping(value = "/checkout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> processOrder(@RequestBody OrderRequest request) {
        Map<String, Object> response = new HashMap<>();

        double total = 0;
        if (request.getItems() != null) {
            for (CartItem item : request.getItems()) {
                total += item.getPrice() * item.getQuantity();
            }
        }
        
        PaymentStrategy paymentStrategy;

        if ("credit_card".equalsIgnoreCase(request.getPaymentMethod())) {
            String name = request.getPaymentDetails().get("name");
            String cardNumber = request.getPaymentDetails().get("cardNumber");
            paymentStrategy = new CreditCardPayment(name, cardNumber);
        } else if ("paypal".equalsIgnoreCase(request.getPaymentMethod())) {
            String email = request.getPaymentDetails().get("email");
            paymentStrategy = new PayPalPayment(email);
        } else {
            response.put("success", false);
            response.put("message", "Método de pago no soportado.");
            return ResponseEntity.badRequest().body(response);
        }

        boolean paymentSuccess = paymentStrategy.pay(total);

        if (paymentSuccess) {
            response.put("success", true);
            response.put("message", "¡Orden realizada y pagada con éxito usando Strategy!");
            response.put("totalPaid", total);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "El pago fue rechazado.");
            return ResponseEntity.status(400).body(response);
        }
    }

    // =========================================================================
    // 2. COMPATIBLE CON TU PÁGINA WEB (SÓLO ENTIENDE FORMULARIOS)
    // =========================================================================
    @PostMapping(value = "/checkout", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public String procesarPagoWeb(
            @RequestParam("paymentMethod") String paymentMethod,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "cardNumber", required = false) String cardNumber,
            @RequestParam(value = "email", required = false) String email) {
        
        double total = 125.00; // Total de tu HTML fijo
        PaymentStrategy paymentStrategy;

        if ("credit_card".equalsIgnoreCase(paymentMethod)) {
            paymentStrategy = new CreditCardPayment(name, cardNumber);
        } else if ("paypal".equalsIgnoreCase(paymentMethod)) {
            paymentStrategy = new PayPalPayment(email);
        } else {
            return "<h2>Método de pago no soportado.</h2><br><a href='/index.html'>Regresar</a>";
        }

        boolean paymentSuccess = paymentStrategy.pay(total);

        if (paymentSuccess) {
            return "<div style='text-align: center; margin-top: 50px; font-family: Arial, sans-serif;'>"
                    + "<h1 style='color: #198754;'>🛒 ¡Pago Exitoso con Strategy!</h1>"
                    + "<p style='font-size: 18px;'>Se han cobrado <b>$" + total + "</b> usando la estrategia <b>" + paymentMethod.toUpperCase() + "</b>.</p>"
                    + "<br><a href='/index.html' style='padding: 10px 20px; background-color: #0d6efd; color: white; text-decoration: none; border-radius: 5px;'>Volver al Carrito</a>"
                    + "</div>";
        } else {
            return "<h2>El pago fue rechazado por la estrategia elegida.</h2><br><a href='/index.html'>Regresar</a>";
        }
    }
}