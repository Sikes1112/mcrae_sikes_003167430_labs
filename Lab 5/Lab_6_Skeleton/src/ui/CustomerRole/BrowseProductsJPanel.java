/*
 * BrowseProducts.java
 *
 * Created on October 10, 2008, 9:10 AM
 */
package ui.CustomerRole;

import model.Product;
import model.Supplier;
import model.SupplierDirectory;
import model.MasterOrderList;
import model.Order;
import model.OrderItem;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.ArrayList;
import java.text.ParseException;
import java.text.ParsePosition;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.table.DefaultTableModel;


/**
 *
 * @author Rushabh
 */
public class BrowseProductsJPanel extends javax.swing.JPanel {

    private JPanel userProcessContainer;
    private SupplierDirectory supplierDirectory;
    private MasterOrderList masterOrderList;
    private Order currentOrder;

    /** Creates new form BrowseProducts */
    public BrowseProductsJPanel(JPanel userProcessContainer, SupplierDirectory supplierDirectory, MasterOrderList masterOrderList) {
        this.userProcessContainer = userProcessContainer;
        this.supplierDirectory = supplierDirectory;
        this.masterOrderList = masterOrderList;
        currentOrder = new Order();
        initComponents();
        refreshCartTable();
        populateCombo();
        populateProductTable();
    }

    public static boolean confirmCartExit(JPanel container) {
        ArrayList<BrowseProductsJPanel> carts = new ArrayList<BrowseProductsJPanel>();
        for (Component component : container.getComponents()) {
            if (component instanceof BrowseProductsJPanel) {
                BrowseProductsJPanel browse = (BrowseProductsJPanel) component;
                if (!browse.currentOrder.getOrderItemList().isEmpty()
                        && !browse.masterOrderList.getOrderList().contains(browse.currentOrder)) {
                    carts.add(browse);
                }
            }
        }
        if (carts.isEmpty()) {
            return true;
        }
        BrowseProductsJPanel owner = carts.get(0);
        if (owner.confirmCartCancellation() != JOptionPane.YES_OPTION) {
            return false;
        }

        ArrayList<Product> products = new ArrayList<Product>();
        ArrayList<Long> restoredAvailability = new ArrayList<Long>();
        ArrayList<Order> orders = new ArrayList<Order>();
        for (BrowseProductsJPanel browse : carts) {
            if (orders.contains(browse.currentOrder)) {
                continue;
            }
            orders.add(browse.currentOrder);
            for (OrderItem item : browse.currentOrder.getOrderItemList()) {
                Product product = item == null ? null : item.getProduct();
                if (product == null || item.getQuantity() <= 0 || product.getAvailability() < 0) {
                    JOptionPane.showMessageDialog(owner, "Cannot cancel this cart because its inventory data is invalid.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                int index = -1;
                for (int i = 0; i < products.size(); i++) {
                    if (products.get(i) == product) {
                        index = i;
                        break;
                    }
                }
                if (index < 0) {
                    products.add(product);
                    restoredAvailability.add((long) product.getAvailability());
                    index = products.size() - 1;
                }
                long availability = restoredAvailability.get(index) + item.getQuantity();
                if (availability > Integer.MAX_VALUE) {
                    JOptionPane.showMessageDialog(owner, "Cannot cancel this cart because restored availability exceeds the integer range.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                restoredAvailability.set(index, availability);
            }
        }
        // Apply only after every item has been validated; repeated Product references were combined.
        for (int i = 0; i < products.size(); i++) {
            products.get(i).setAvailability(restoredAvailability.get(i).intValue());
        }
        for (BrowseProductsJPanel browse : carts) {
            browse.currentOrder = new Order();
            browse.refreshProductTable();
            browse.refreshCartTable();
        }
        return true;
    }

    protected int confirmCartCancellation() {
        return JOptionPane.showConfirmDialog(this, "Cancel your cart and return the items to stock?", "Cancel Cart", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    }

    private void populateCombo() {
        cmbSupplier.removeAllItems();
        for (Supplier supplier : supplierDirectory.getSupplierlist()) {
            cmbSupplier.addItem(supplier);
        }
    }

    private void populateProductTable() {
        DefaultTableModel model = (DefaultTableModel) tblProductCatalog.getModel();
        model.setRowCount(0);
        Supplier supplier = (Supplier) cmbSupplier.getSelectedItem();
        if (supplier == null) {
            return;
        }
        for (Product product : supplier.getProductCatalog().getProductcatalog()) {
            Object[] row = new Object[4];
            row[0] = product;
            row[1] = product.getModelNumber();
            row[2] = product.getPrice();
            row[3] = product.getAvailability();
            model.addRow(row);
        }
    }

    private void populateProductTable(String keyword) {
        DefaultTableModel model = (DefaultTableModel) tblProductCatalog.getModel();
        model.setRowCount(0);
        for (Supplier supplier : supplierDirectory.getSupplierlist()) {
            for (Product product : supplier.getProductCatalog().getProductcatalog()) {
                if (keyword.equalsIgnoreCase(product.getProdName())) {
                    Object[] row = new Object[4];
                    row[0] = product;
                    row[1] = product.getModelNumber();
                    row[2] = product.getPrice();
                    row[3] = product.getAvailability();
                    model.addRow(row);
                }
            }
        }
    }

    

    private void refreshProductTable() {
        DefaultTableModel model = (DefaultTableModel) tblProductCatalog.getModel();
        for (int row = 0; row < model.getRowCount(); row++) {
            Product product = (Product) model.getValueAt(row, 0);
            model.setValueAt(product.getModelNumber(), row, 1);
            model.setValueAt(product.getPrice(), row, 2);
            model.setValueAt(product.getAvailability(), row, 3);
        }
    }

    private void refreshCartTable() {
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        OrderItem selectedItem = null;
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow >= 0) {
            selectedItem = (OrderItem) model.getValueAt(tblCart.convertRowIndexToModel(selectedRow), 0);
        }
        model.setRowCount(0);
        int restoredRow = -1;
        for (OrderItem item : currentOrder.getOrderItemList()) {
            Object[] row = new Object[4];
            row[0] = item;
            row[1] = item.getSalesPrice();
            row[2] = item.getQuantity();
            row[3] = item.getSalesPrice() * item.getQuantity();
            model.addRow(row);
            if (item == selectedItem) {
                restoredRow = model.getRowCount() - 1;
            }
        }
        if (restoredRow >= 0) {
            int viewRow = tblCart.convertRowIndexToView(restoredRow);
            tblCart.setRowSelectionInterval(viewRow, viewRow);
        }
    }

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        btnBack = new javax.swing.JButton();
        lblSupplier = new javax.swing.JLabel();
        cmbSupplier = new javax.swing.JComboBox();
        txtSearch = new javax.swing.JTextField();
        btnSearchProduct = new javax.swing.JButton();
        lblProductCatalogue = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductCatalog = new javax.swing.JTable();
        lblSalesPrice = new javax.swing.JLabel();
        txtSalesPrice = new javax.swing.JTextField();
        lblQuantity = new javax.swing.JLabel();
        spnQuantity = new javax.swing.JSpinner();
        btnAddToCart = new javax.swing.JButton();
        btnProductDetails = new javax.swing.JButton();
        lblItemsInCart = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        txtNewQuantity = new javax.swing.JTextField();
        btnModifyQuantity = new javax.swing.JButton();
        btnViewOrderItem = new javax.swing.JButton();
        btnRemoveOrderItem = new javax.swing.JButton();
        btnCheckOut = new javax.swing.JButton();

        setBackground(new java.awt.Color(240, 240, 240));
        setPreferredSize(new java.awt.Dimension(650, 600));

        lblTitle.setBackground(new java.awt.Color(0, 0, 0));
        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(204, 0, 0));
        lblTitle.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTitle.setIcon(new javax.swing.ImageIcon(getClass().getResource("/res/logoPleaseBuySmall.png"))); // NOI18N
        lblTitle.setText("Have a wonderful shopping experience!");
        lblTitle.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        lblTitle.setIconTextGap(20);

        btnBack.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        btnBack.setText("<< Back");
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        lblSupplier.setText("Supplier:");

        cmbSupplier.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSupplierActionPerformed(evt);
            }
        });

        btnSearchProduct.setText("Search Product");
        btnSearchProduct.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchProductActionPerformed(evt);
            }
        });

        lblProductCatalogue.setText("Product Catalog:");

        tblProductCatalog.setFont(new java.awt.Font("Lucida Grande", 0, 13)); // NOI18N
        tblProductCatalog.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Name", "Product Id", "Price", "Avail"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblProductCatalog);

        lblSalesPrice.setText("Sales Price:");

        lblQuantity.setText("Quantity:");

        spnQuantity.setModel(new javax.swing.SpinnerNumberModel(0, 0, null, 1));

        btnAddToCart.setText("Add to Cart");
        btnAddToCart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddToCartActionPerformed(evt);
            }
        });

        btnProductDetails.setText("View Product Details");
        btnProductDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProductDetailsActionPerformed(evt);
            }
        });

        lblItemsInCart.setText("Items in cart:");

        tblCart.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Item Name", "Price", "Quantity", "Total Amount"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblCart);

        btnModifyQuantity.setText("Modify Quantity");
        btnModifyQuantity.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModifyQuantityActionPerformed(evt);
            }
        });

        btnViewOrderItem.setText("View Item");
        btnViewOrderItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewOrderItemActionPerformed(evt);
            }
        });

        btnRemoveOrderItem.setText("Remove");
        btnRemoveOrderItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveOrderItemActionPerformed(evt);
            }
        });

        btnCheckOut.setFont(new java.awt.Font("Lucida Grande", 1, 18)); // NOI18N
        btnCheckOut.setText("Check out");
        btnCheckOut.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckOutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(lblProductCatalogue)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cmbSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnSearchProduct))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblSalesPrice)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtSalesPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(lblQuantity)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(spnQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnAddToCart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnProductDetails, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 590, Short.MAX_VALUE)
                        .addComponent(lblItemsInCart)
                        .addComponent(jScrollPane2)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(btnModifyQuantity)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(txtNewQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnViewOrderItem)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnRemoveOrderItem)))
                    .addComponent(btnCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(36, 36, 36)
                        .addComponent(lblTitle)))
                .addContainerGap(30, Short.MAX_VALUE))
        );

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {spnQuantity, txtSalesPrice});

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitle)
                    .addComponent(btnBack))
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearchProduct, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblProductCatalogue)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnProductDetails)
                    .addComponent(lblSalesPrice)
                    .addComponent(txtSalesPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblQuantity)
                    .addComponent(spnQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddToCart))
                .addGap(18, 18, 18)
                .addComponent(lblItemsInCart)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnViewOrderItem)
                    .addComponent(btnRemoveOrderItem)
                    .addComponent(btnModifyQuantity)
                    .addComponent(txtNewQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnCheckOut, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {jScrollPane1, jScrollPane2});

    }// </editor-fold>//GEN-END:initComponents

    private void btnAddToCartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddToCartActionPerformed
        int selectedRow = tblProductCatalog.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product product = (Product) tblProductCatalog.getModel().getValueAt(tblProductCatalog.convertRowIndexToModel(selectedRow), 0);
        double salesPrice;
        try {
            salesPrice = Double.parseDouble(txtSalesPrice.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a finite sales price.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!Double.isFinite(salesPrice)) {
            JOptionPane.showMessageDialog(this, "Enter a finite sales price.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (salesPrice < product.getPrice()) {
            JOptionPane.showMessageDialog(this, "Sales price must be at least the catalog price.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JSpinner.NumberEditor quantityEditor = (JSpinner.NumberEditor) spnQuantity.getEditor();
        String quantityText = quantityEditor.getTextField().getText().trim();
        ParsePosition position = new ParsePosition(0);
        Number enteredQuantity = quantityEditor.getFormat().parse(quantityText, position);
        if (enteredQuantity == null || position.getIndex() != quantityText.length()
                || !Double.isFinite(enteredQuantity.doubleValue())
                || enteredQuantity.doubleValue() <= 0 || enteredQuantity.doubleValue() > Integer.MAX_VALUE
                || enteredQuantity.doubleValue() != Math.floor(enteredQuantity.doubleValue())) {
            JOptionPane.showMessageDialog(this, "Enter a whole-number quantity greater than zero.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int quantity = enteredQuantity.intValue();
        try {
            spnQuantity.commitEdit();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Enter a whole-number quantity greater than zero.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        OrderItem existingItem = null;
        for (OrderItem item : currentOrder.getOrderItemList()) {
            if (item.getProduct() == product) {
                existingItem = item;
                break;
            }
        }
        boolean retainedPrice = false;
        if (existingItem == null) {
            if (quantity > product.getAvailability()) {
                JOptionPane.showMessageDialog(this, "Not enough product availability.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            currentOrder.addNewOrderItem(product, salesPrice, quantity);
            product.setAvailability(product.getAvailability() - quantity);
        } else {
            int oldQuantity = existingItem.getQuantity();
            long capacity = (long) product.getAvailability() + oldQuantity;
            if (quantity > capacity) {
                JOptionPane.showMessageDialog(this, "Not enough product availability.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long newAvailability = capacity - quantity;
            if (newAvailability > Integer.MAX_VALUE) {
                JOptionPane.showMessageDialog(this, "Resulting availability exceeds the supported integer range.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Approved provisional policy: replace total quantity and retain the original price.
            retainedPrice = salesPrice != existingItem.getSalesPrice();
            existingItem.setQuantity(quantity);
            product.setAvailability((int) newAvailability);
        }
        refreshProductTable();
        refreshCartTable();
        if (retainedPrice) {
            JOptionPane.showMessageDialog(this, "Quantity updated. The original sales price of "
                    + existingItem.getSalesPrice() + " is retained.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnAddToCartActionPerformed

    private void cmbSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSupplierActionPerformed
        populateProductTable();
    }//GEN-LAST:event_cmbSupplierActionPerformed

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        if (getParent() != userProcessContainer || !(userProcessContainer.getLayout() instanceof CardLayout)) {
            return;
        }
        if (!confirmCartExit(userProcessContainer)) {
            return;
        }
        userProcessContainer.remove(this);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.show(userProcessContainer, "CustomerWorkAreaJPanel");
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnProductDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProductDetailsActionPerformed
        int selectedRow = tblProductCatalog.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product product = (Product) tblProductCatalog.getModel().getValueAt(tblProductCatalog.convertRowIndexToModel(selectedRow), 0);
        ViewProductDetailJPanel productDetails = new ViewProductDetailJPanel(userProcessContainer, product);
        userProcessContainer.add("ViewProductDetailJPanel", productDetails);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.show(userProcessContainer, "ViewProductDetailJPanel");
    }//GEN-LAST:event_btnProductDetailsActionPerformed

    private void btnCheckOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckOutActionPerformed
        if (currentOrder.getOrderItemList().isEmpty()) {
            JOptionPane.showMessageDialog(this, "The cart is empty.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        masterOrderList.addOrder(currentOrder);
        currentOrder = new Order();
        refreshProductTable();
        refreshCartTable();
        txtSalesPrice.setText("");
        txtNewQuantity.setText("");
        spnQuantity.setValue(0);
        ((JSpinner.DefaultEditor) spnQuantity.getEditor()).getTextField().setValue(0);
        JOptionPane.showMessageDialog(this, "Thank you for your purchase!", "Info", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnCheckOutActionPerformed

    private void btnModifyQuantityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModifyQuantityActionPerformed
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a cart item first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OrderItem item = (OrderItem) tblCart.getModel().getValueAt(tblCart.convertRowIndexToModel(selectedRow), 0);
        int newQuantity;
        try {
            newQuantity = Integer.parseInt(txtNewQuantity.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a whole-number quantity greater than zero.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (newQuantity <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a whole-number quantity greater than zero.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Product product = item.getProduct();
        int oldQuantity = item.getQuantity();
        if (!currentOrder.getOrderItemList().contains(item) || oldQuantity <= 0 || product.getAvailability() < 0) {
            JOptionPane.showMessageDialog(this, "Cannot update this item in the current cart.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        long capacity = (long) product.getAvailability() + oldQuantity;
        if (newQuantity > capacity) {
            JOptionPane.showMessageDialog(this, "Not enough product availability.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        long newAvailability = capacity - newQuantity;
        if (newAvailability > Integer.MAX_VALUE) {
            JOptionPane.showMessageDialog(this, "Resulting availability exceeds the supported integer range.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        product.setAvailability((int) newAvailability);
        item.setQuantity(newQuantity);
        refreshProductTable();
        refreshCartTable();
    }//GEN-LAST:event_btnModifyQuantityActionPerformed

    private void btnSearchProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchProductActionPerformed
        String keyword = txtSearch.getText();
        if (keyword.trim().isEmpty()) {
            ((DefaultTableModel) tblProductCatalog.getModel()).setRowCount(0);
            JOptionPane.showMessageDialog(this, "Enter a product name.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        populateProductTable(keyword);
    }//GEN-LAST:event_btnSearchProductActionPerformed

    private void btnRemoveOrderItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveOrderItemActionPerformed
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a cart item first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OrderItem item = (OrderItem) tblCart.getModel().getValueAt(tblCart.convertRowIndexToModel(selectedRow), 0);
        Product product = item.getProduct();
        long restoredAvailability = (long) product.getAvailability() + item.getQuantity();
        if (!currentOrder.getOrderItemList().contains(item) || item.getQuantity() <= 0
                || product.getAvailability() < 0 || restoredAvailability > Integer.MAX_VALUE) {
            JOptionPane.showMessageDialog(this, "Cannot restore availability for this cart item.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        product.setAvailability((int) restoredAvailability);
        currentOrder.deleteItem(item);
        refreshProductTable();
        refreshCartTable();
    }//GEN-LAST:event_btnRemoveOrderItemActionPerformed

    private void btnViewOrderItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewOrderItemActionPerformed
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a cart item first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        OrderItem item = (OrderItem) tblCart.getModel().getValueAt(tblCart.convertRowIndexToModel(selectedRow), 0);
        ViewOrderItemDetailJPanel itemDetails = new ViewOrderItemDetailJPanel(userProcessContainer, item);
        userProcessContainer.add("ViewOrderItemDetailJPanel", itemDetails);
        CardLayout layout = (CardLayout) userProcessContainer.getLayout();
        layout.show(userProcessContainer, "ViewOrderItemDetailJPanel");
    }//GEN-LAST:event_btnViewOrderItemActionPerformed

    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddToCart;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnCheckOut;
    private javax.swing.JButton btnModifyQuantity;
    private javax.swing.JButton btnProductDetails;
    private javax.swing.JButton btnRemoveOrderItem;
    private javax.swing.JButton btnSearchProduct;
    private javax.swing.JButton btnViewOrderItem;
    private javax.swing.JComboBox cmbSupplier;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblItemsInCart;
    private javax.swing.JLabel lblProductCatalogue;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblSalesPrice;
    private javax.swing.JLabel lblSupplier;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JSpinner spnQuantity;
    private javax.swing.JTable tblCart;
    private javax.swing.JTable tblProductCatalog;
    private javax.swing.JTextField txtNewQuantity;
    private javax.swing.JTextField txtSalesPrice;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
