package model;

public class Business {

    private SupplierDirectory supplierDirectory;
    private MasterOrderList masterOrderList;

    public Business() {
        supplierDirectory = new SupplierDirectory();
        masterOrderList = new MasterOrderList();
    }

    public SupplierDirectory getSupplierDirectory() {
        return supplierDirectory;
    }

    public MasterOrderList getMasterOrderList() {
        return masterOrderList;
    }
}
