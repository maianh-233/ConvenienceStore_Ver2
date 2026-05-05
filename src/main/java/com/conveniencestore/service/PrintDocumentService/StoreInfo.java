package com.conveniencestore.service.PrintDocumentService;

public class StoreInfo {
    private String name;
    private String address;
    private String phone;

    public StoreInfo(String name, String address, String phone) {
        this.name = name;
        this.address = address;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
}