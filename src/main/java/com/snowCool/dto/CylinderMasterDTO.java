package com.snowCool.dto;

public class CylinderMasterDTO {
	
	private int id;

	private String cylinderName;
	
	private String srno;
	
	private String batchNo;
	
	private String manufacturingDate;
	
	private String testingDate;
	
	private String cylinderCapacity;

	public String getCylinderName() {
		return cylinderName;
	}

	public void setCylinderName(String cylinderName) {
		this.cylinderName = cylinderName;
	}


	public String getSrno() {
		return srno;
	}

	public void setSrno(String srno) {
		this.srno = srno;
	}

	public String getBatchNo() {
		return batchNo;
	}

	public void setBatchNo(String batchNo) {
		this.batchNo = batchNo;
	}
	

	public String getManufacturingDate() {
		return manufacturingDate;
	}

	public void setManufacturingDate(String manufacturingDate) {
		this.manufacturingDate = manufacturingDate;
	}

	public String getTestingDate() {
		return testingDate;
	}

	public void setTestingDate(String testingDate) {
		this.testingDate = testingDate;
	}

	public String getCylinderCapacity() {
		return cylinderCapacity;
	}

	public void setCylinderCapacity(String cylinderCapacity) {
		this.cylinderCapacity = cylinderCapacity;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "CylinderMasterDTO [id=" + id + ", cylinderName=" + cylinderName + ", srno=" + srno + ", batchNo="
				+ batchNo + ", manufacturingDate=" + manufacturingDate + ", testingDate=" + testingDate
				+ ", cylinderCapacity=" + cylinderCapacity + "]";
	}

	
}
