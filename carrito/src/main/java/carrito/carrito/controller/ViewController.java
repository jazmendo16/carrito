package carrito.carrito.controller;

import carrito.carrito.strategy.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ViewController {

    // Abre la página web directo en http://localhost:8080/
    @GetMapping("/")
    public String mostrarCarrito() {
        return "index"; 
    }

    // Procesa los botones de la página web
    @PostMapping("/web/checkout")
    @ResponseBody // <-- Esto procesa el formulario directo y evita el error POST
    public String procesarPagoWeb(
            @RequestParam("paymentMethod") String paymentMethod,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "cardNumber", required = false) String cardNumber,
            @RequestParam(value = "email", required = false) String email) {
        
        double total = 125.00; 
        PaymentStrategy paymentStrategy;

        // Selección dinámica de la Estrategia (Strategy Pattern)
        if ("credit_card".equalsIgnoreCase(paymentMethod)) {
            paymentStrategy = new CreditCardPayment(name, cardNumber);
        } else if ("paypal".equalsIgnoreCase(paymentMethod)) {
            paymentStrategy = new PayPalPayment(email);
        } else {
            return "<h2>Método de pago no soportado.</h2><br><a href='/'>Regresar</a>";
        }

        // Ejecutar el método de la estrategia elegida
        boolean paymentSuccess = paymentStrategy.pay(total);

        if (paymentSuccess) {
            return "<div style='text-align: center; margin-top: 50px; font-family: Arial, sans-serif;'>"
                    + "<h1 style='color: #198754;'>🎉 ¡Pago Exitoso con Strategy!</h1>"
                    + "<p style='font-size: 18px;'>Se han cobrado <b>$" + total + "</b> usando la estrategia: <b>" + paymentMethod.toUpperCase() + "</b>.</p>"
                    + "<br><a href='/' style='padding: 10px 20px; background-color: #0d6efd; color: white; text-decoration: none; border-radius: 5px;'>Volver al Carrito</a>"
                    + "</div>";
        } else {
            return "<h2>El pago fue rechazado por la estrategia.</h2><br><a href='/'>Regresar</a>";
        }
    }
}