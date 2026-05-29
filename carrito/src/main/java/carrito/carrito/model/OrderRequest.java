/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */



/**
 *
 * @author YEYMI
 */
package carrito.carrito.model;

import java.util.List;
import java.util.Map;

public class OrderRequest {
    private List<CartItem> items;
    private String paymentMethod; // Recibirá "credit_card" o "paypal"
    private Map<String, String> paymentDetails; // Guardará dinámicamente datos como email o tarjeta

    public OrderRequest() {}

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public Map<String, String> getPaymentDetails() { return paymentDetails; }
    public void setPaymentDetails(Map<String, String> paymentDetails) { this.paymentDetails = paymentDetails; }
}