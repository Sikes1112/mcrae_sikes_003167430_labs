package model;

import java.util.ArrayList;

public class Order {

    private ArrayList<OrderItem> orderItemList;

    public Order() {
        orderItemList = new ArrayList<OrderItem>();
    }

    public ArrayList<OrderItem> getOrderItemList() {
        return orderItemList;
    }

    public void addNewOrderItem(Product product, double salesPrice, int quantity) {
        OrderItem item = new OrderItem(product, salesPrice, quantity);
        orderItemList.add(item);
    }

    public void deleteItem(OrderItem item) {
        orderItemList.remove(item);
    }
}
