package com.snowCool.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.snowCool.model.ChallanType;
import com.snowCool.model.CylinderMaster;

public interface CylinderMasterRepository extends JpaRepository<CylinderMaster, Integer>
{
	Page<CylinderMaster> findAll(Pageable pageable);
	
	@Query("SELECT c FROM CylinderMaster c WHERE " +
	           "(:cylinderName IS NULL OR LOWER(c.cylinderName) LIKE LOWER(CONCAT('%', :cylinderName, '%'))) AND " +
	           "(:srno IS NULL OR LOWER(c.srno) LIKE LOWER(CONCAT('%', :srno, '%'))) AND " +
	           "(:batchNo IS NULL OR LOWER(c.batchNo) LIKE LOWER(CONCAT('%', :batchNo, '%'))) AND " +
	           "(:fromManufDate IS NULL OR STR_TO_DATE(c.manufacturingDate, '%Y-%m-%d') >= STR_TO_DATE(:fromManufDate, '%Y-%m-%d')) AND " +
	           "(:toManufDate IS NULL OR STR_TO_DATE(c.manufacturingDate, '%Y-%m-%d') <= STR_TO_DATE(:toManufDate, '%Y-%m-%d')) AND " +
	           "(:testingDate IS NULL OR c.testingDate = :testingDate) AND " +
	           "(:cylinderCapacity IS NULL OR c.cylinderCapacity = :cylinderCapacity)")
	    Page<CylinderMaster> search(
	        @Param("cylinderName") String cylinderName,
	        @Param("srno") String srno,
	        @Param("batchNo") String batchNo,
	        @Param("fromManufDate") String fromManufacturingDate,
	        @Param("toManufDate") String toManufacturingDate,
	        @Param("testingDate") String testingDate,
	        @Param("cylinderCapacity") String cylinderCapacity,
	        Pageable pageable
	    );
	
	@Query("SELECT new map(c.srno as srno, c.batchNo as batchNo) " +
		       "FROM CylinderMaster c " +
		       "WHERE (:cylinderName IS NULL OR LOWER(c.cylinderName) LIKE LOWER(CONCAT('%', :cylinderName, '%'))) " +
		       "  AND (:srnoPart IS NULL OR LOWER(c.srno) LIKE LOWER(CONCAT('%', :srnoPart, '%'))) " +
		       "ORDER BY c.srno ASC")
		List<Map<String, Object>> findSrNoAndBatchNo(
		    @Param("cylinderName") String cylinderName,
		    @Param("srnoPart") String srnoPart
		);
	
	@Query("SELECT DISTINCT c.srno FROM CylinderMaster c ORDER BY c.srno ASC")
    List<String> findAllSrNos();
}
