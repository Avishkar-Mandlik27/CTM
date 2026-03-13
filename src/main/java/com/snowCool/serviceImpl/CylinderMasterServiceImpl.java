package com.snowCool.serviceImpl;

import java.util.List;
import java.util.Map;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.snowCool.dto.CylinderMasterDTO;
import com.snowCool.exception.CustomException;
import com.snowCool.model.CylinderMaster;
import com.snowCool.repositories.CylinderMasterRepository;
import com.snowCool.service.CylinderMasterService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@Service
public class CylinderMasterServiceImpl implements CylinderMasterService{
	
	@Autowired
	private CylinderMasterRepository cylinderMasterRepository;     
	
	private CylinderMaster dtoToEntity(CylinderMasterDTO cylinderMasterDTO)
	{
		CylinderMaster cylinderMaster = new CylinderMaster();
		cylinderMaster.setId(cylinderMasterDTO.getId());
		cylinderMaster.setBatchNo(cylinderMasterDTO.getBatchNo());
		cylinderMaster.setCylinderName(cylinderMasterDTO.getCylinderName());
		cylinderMaster.setSrno(cylinderMasterDTO.getSrno());
		cylinderMaster.setManufacturingDate(cylinderMasterDTO.getManufacturingDate());
		cylinderMaster.setTestingDate(cylinderMasterDTO.getTestingDate());
		cylinderMaster.setCylinderCapacity(cylinderMasterDTO.getCylinderCapacity());
		
		System.out.println(cylinderMaster);
		
		return cylinderMaster;
	}
	
	public CylinderMaster saveCylinderMaster(@RequestBody CylinderMasterDTO cylinderMasterDTO)
	{
		try 
		{
			CylinderMaster cylinderMaster = dtoToEntity(cylinderMasterDTO);
			
			return cylinderMasterRepository.save(cylinderMaster);
		}  
		catch (DataIntegrityViolationException e) {
			
        	Throwable rootCause = e.getCause();
        	
        	if(rootCause instanceof  ConstraintViolationException cvex)
        	{
        		if(cvex.getConstraintName() != null)
        		{
        			if(cvex.getConstraintName().contains("uk_cylinder_srno"))
        			{
        				throw new CustomException("Cylinder with this "+cylinderMasterDTO.getSrno()+" SrNo already exists , Please enter a unique SrNo", HttpStatus.BAD_REQUEST);
        			}
        		}
        	}

        	throw new CustomException("Cylinder with this details already exists", HttpStatus.BAD_REQUEST);
		}
			
	}
	
	public CylinderMaster getCylinderMasterById(int id)
	{
		CylinderMaster cylinderMaster = cylinderMasterRepository.findById(id).orElse(null);
	
		if(cylinderMaster == null)
		{
			throw new CustomException("Cylinder with id : "+id+" not found", HttpStatus.NOT_FOUND);
		}
		
		return cylinderMaster;
	}

	@Override
	public Page<CylinderMaster> search(String cylinderName, String srno, String batchNo, String fromManufacturingDate,
			String toManufacturingDate, String testingDate, String cylinderCapacity, Pageable pageable) {
		
		try {

			Page<CylinderMaster> cylinderMasterPage = cylinderMasterRepository.search(cylinderName, srno, batchNo, fromManufacturingDate, toManufacturingDate, testingDate, cylinderCapacity, pageable);
			
			if(!cylinderMasterPage.isEmpty())
			{
				return cylinderMasterPage;
			}
			else
			{
				throw new CustomException("Cylinder Not Found", HttpStatus.NOT_FOUND);
			}
			
		} catch (Exception e) {
			
			e.printStackTrace();
			return null;
		}
	}
	
	@Override
    public CylinderMaster updateCylinderMaster(int id, CylinderMasterDTO dto) {

        // Find existing record
        CylinderMaster existing = cylinderMasterRepository.findById(id)
                .orElseThrow(() -> new CustomException("Cylinder with id : " + id + " not found", HttpStatus.NOT_FOUND));

        boolean hasChanges = false;

        // Update only fields that are provided in DTO and different from current value
        if (dto.getCylinderName() != null && !dto.getCylinderName().equals(existing.getCylinderName())) {
            existing.setCylinderName(dto.getCylinderName());
            hasChanges = true;
        }

        if (dto.getSrno() != null && !dto.getSrno().equals(existing.getSrno())) {
            existing.setSrno(dto.getSrno());
            hasChanges = true;
        }

        if (dto.getBatchNo() != null && !dto.getBatchNo().equals(existing.getBatchNo())) {
            existing.setBatchNo(dto.getBatchNo());
            hasChanges = true;
        }

        // Add similar blocks for other fields when they exist in DTO
        // Example:
         if (dto.getManufacturingDate() != null && !dto.getManufacturingDate().equals(existing.getManufacturingDate())) {
             existing.setManufacturingDate(dto.getManufacturingDate());
             hasChanges = true;
         }
         if (dto.getTestingDate() != null && !dto.getTestingDate().equals(existing.getTestingDate())) {
             existing.setTestingDate(dto.getTestingDate());
             hasChanges = true;
         }
         if (dto.getCylinderCapacity() != null && !dto.getCylinderCapacity().equals(existing.getCylinderCapacity())) {
             existing.setCylinderCapacity(dto.getCylinderCapacity());
             hasChanges = true;
         }

        // Save only if at least one field was changed
        if (hasChanges) {
            return cylinderMasterRepository.save(existing);
        } else {
            // Nothing changed → return existing record (no DB write)
            return existing;
        }
    }
	
	public List<Map<String, Object>> getSrNos(String cylinderName,String srnoPart) {
	    if (srnoPart != null && !srnoPart.trim().isEmpty()) {
	        return cylinderMasterRepository.findSrNoAndBatchNo(cylinderName, srnoPart.trim());
	    } else {
	        return cylinderMasterRepository.findSrNoAndBatchNo(cylinderName,"");
	    }
	}
	
	
	public void deleteCylinderMaster(int id)
	{
		CylinderMaster cylinderMaster = cylinderMasterRepository.findById(id).orElse(null);
		
		if(cylinderMaster == null)
		{
			throw new CustomException("Cylinder with id : "+id+"is not found to delete", HttpStatus.NOT_FOUND);
		}
		
		cylinderMasterRepository.delete(cylinderMaster);
	}
	
}
