package com.snowCool.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "challan_item")
public class ChallanItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    private Challan challan;

    private String name;
    private int deliveredQty;
    private int receivedQty;

    // Replace JSON/array column with a join table of serial numbers
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "challan_item_srno", joinColumns = @JoinColumn(name = "challan_item_id"))
    @Column(name = "sr_no")
    private List<String> srNos = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "challan_item_batchno", joinColumns = @JoinColumn(name = "challan_item_id"))
    @Column(name = "batch_no")
    private List<String> batchNos = new ArrayList<>();
    
    @Column(name = "goods_item_id")
    private Integer goodsItemId;

    private String type;
    
    private int openingBalance ;
    
    private int closingBalance;

    public ChallanItem() {}

    public ChallanItem(int id, Challan challan, String name, int deliveredQty, int receivedQty, String[] srNo,
            Integer goodsItemId, String type) {
        this.id = id;
        this.challan = challan;
        this.name = name;
        this.deliveredQty = deliveredQty;
        this.receivedQty = receivedQty;
        setSrNo(srNo);
        this.goodsItemId = goodsItemId;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Challan getChallan() { return challan; }
    public void setChallan(Challan challan) { this.challan = challan; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getDeliveredQty() { return deliveredQty; }
    public void setDeliveredQty(int deliveredQty) { this.deliveredQty = deliveredQty; }
    public int getReceivedQty() { return receivedQty; }
    public void setReceivedQty(int receivedQty) { this.receivedQty = receivedQty; }

    // Backward-compatible API: expose String[] but store internally as List<String>
    public String[] getSrNo() {
        return srNos == null ? null : srNos.toArray(new String[0]);
    }
    public void setSrNo(String[] srNo) {
        if (srNo == null) this.srNos = new ArrayList<>();
        else this.srNos = new ArrayList<>(Arrays.asList(srNo));
    }   
    
    public int getOpeningBalance() {return openingBalance;}
	public void setOpeningBalance(int openingBalance) {this.openingBalance = openingBalance;}

	public Integer getGoodsItemId() { return goodsItemId; }
    public void setGoodsItemId(Integer goodsItemId) { this.goodsItemId = goodsItemId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

	public int getClosingBalance() {return closingBalance;}
	public void setClosingBalance(int closingBalance) {this.closingBalance = closingBalance;}

	public List<String> getSrNos() {
		return srNos;
	}

	public void setSrNos(List<String> srNos) {
		this.srNos = srNos;
	}

	public String[] getBatchNo() {
	        return batchNos == null ? null : batchNos.toArray(new String[0]);
	    }
	public void setBatchNo(String[] srNo) {
	        if (srNo == null) this.batchNos = new ArrayList<>();
	        else this.batchNos = new ArrayList<>(Arrays.asList(srNo));
	}
	
}
