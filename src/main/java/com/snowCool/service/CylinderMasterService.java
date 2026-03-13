package com.snowCool.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.snowCool.dto.CylinderMasterDTO;
import com.snowCool.model.CylinderMaster;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

public interface CylinderMasterService {
	
	public CylinderMaster saveCylinderMaster(@RequestBody CylinderMasterDTO cylinderMasterDTO);
	
	public CylinderMaster getCylinderMasterById(int id);
	
	public Page<CylinderMaster> search( String cylinderName, String srno, String batchNo, String fromManufacturingDate, String toManufacturingDate, String testingDate, String cylinderCapacity,Pageable pageable);

	public CylinderMaster updateCylinderMaster(int id, CylinderMasterDTO dto);
	
	public List<Map<String, Object>> getSrNos(String cylinderName,String srnoPart);
	
	public void deleteCylinderMaster(int id);
}
