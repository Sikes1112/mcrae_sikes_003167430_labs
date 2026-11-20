package model;

import java.util.ArrayList;

public class MasterOrderList {

    private ArrayList<Order> orderList;

    public MasterOrderList() {
        orderList = new ArrayList<Order>();
    }

    public ArrayList<Order> getOrderList() {
        return orderList;
    }

    public void addOrder(Order order) {
        orderList.add(order);
    }
}
