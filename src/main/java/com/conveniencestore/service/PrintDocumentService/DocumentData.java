package com.conveniencestore.service.PrintDocumentService;

import java.time.LocalDateTime;
import java.util.List;

public class DocumentData {

    private StoreInfo store;

    private String title;
    private String number;
    private LocalDateTime createdAt;

    private String createdBy;
    private String approvedBy;
    private String partnerName;

    private List<DocumentItem> items;
    private MoneySummary summary;
    private String note;

    public StoreInfo getStore() { return store; }
    public void setStore(StoreInfo store) { this.store = store; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }

    public List<DocumentItem> getItems() { return items; }
    public void setItems(List<DocumentItem> items) { this.items = items; }

    public MoneySummary getSummary() { return summary; }
    public void setSummary(MoneySummary summary) { this.summary = summary; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
