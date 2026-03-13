package com.snowCool.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.snowCool.config.JwtUtil;
import com.snowCool.dto.CylinderMasterDTO;
import com.snowCool.exception.CustomException;
import com.snowCool.model.CylinderMaster;
import com.snowCool.model.User;
import com.snowCool.repositories.UserRepository;
import com.snowCool.service.CylinderMasterService;
import com.snowCool.util.AccessControlUtil;


@RestController
@RequestMapping("/api/v1/cylinderMaster")
public class CylinderMasterController {
	
	private Logger logger = LoggerFactory.getLogger(CylinderMasterController.class);
	
	@Autowired
	private JwtUtil jwtUtil;
	
	@Autowired
    private UserRepository userRepository;
	
	@Autowired
	private CylinderMasterService cylinderMasterService;
	
	
	private User extractUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new CustomException("MissinCustomExceptionion header",HttpStatus.UNAUTHORIZED);
        }
        String token = authHeader.substring(7);
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            logger.info("[GoodsItems] Authenticated username: {}", username);
            User user = userRepository.findByUsername(username);
            if (user == null) throw new CustomException("Invalid token user",HttpStatus.UNAUTHORIZED);
            if (user.getActive() != null && !user.getActive()) {
                throw new CustomException("Account disabled",HttpStatus.FORBIDDEN);
            }
            return user;
        } catch (CustomException e) {
            throw e;
        } catch (Exception ex) {
            throw new CustomException("Invalid token",HttpStatus.UNAUTHORIZED);
        }
    }
	
	private void assertChallanAccess(User user) {
        if (!AccessControlUtil.hasPermission(user, user.getCanManageChallan())) {
            throw new CustomException("Access denied: challan management not permitted",HttpStatus.FORBIDDEN);
        }
    }
	

	@PostMapping("/create")
    public ResponseEntity<CylinderMaster> createCylinderMaster(
           @RequestBody  CylinderMasterDTO cylinderMasterDTO,@RequestHeader(value = "Authorization", required = false) String authHeader) 
	{
		 User user = extractUser(authHeader);
         assertChallanAccess(user);
         System.out.println(user);
         System.out.println(cylinderMasterDTO);
        CylinderMaster saved = cylinderMasterService.saveCylinderMaster(cylinderMasterDTO);
        return ResponseEntity.status(HttpStatus.OK).body(saved);
    }

    // 2. Get Cylinder Master by ID
    @GetMapping("/{id}")
    public ResponseEntity<CylinderMaster> getCylinderMaster(@PathVariable int id,@RequestHeader(value = "Authorization", required = false) String authHeader) {
        
    	User user = extractUser(authHeader);
        assertChallanAccess(user);
    	
        CylinderMaster cylinderMaster = cylinderMasterService.getCylinderMasterById(id);
        return ResponseEntity.ok(cylinderMaster);
    }
	
	// Advanced search
	@GetMapping("/cylinders")
	public ResponseEntity<Page<CylinderMaster>> searchCylinders(
	        @RequestParam(required = false) String cylinderName,
	        @RequestParam(required = false) String srno,
	        @RequestParam(required = false) String batchNo,
	        @RequestParam(required = false) String fromManufacturingDate,
	        @RequestParam(required = false) String toManufacturingDate,
	        @RequestParam(required = false) String testingDate,
	        @RequestParam(required = false) String cylinderCapacity,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "20") int size,
	        @RequestParam(defaultValue = "id") String sortBy,
	        @RequestParam(defaultValue = "ASC") String direction,
	        @RequestHeader(value = "Authorization", required = false) String authHeader) {

		User user = extractUser(authHeader);
        assertChallanAccess(user);
		
	    Sort sort = getSafeSort(direction, sortBy);
	    Pageable pageable = PageRequest.of(page, size, sort);

	    Page<CylinderMaster> result = cylinderMasterService.search(
	            cylinderName, srno, batchNo,
	            fromManufacturingDate, toManufacturingDate,
	            testingDate, cylinderCapacity,
	            pageable
	    );

	    return ResponseEntity.ok(result);
	}

	// Helper method (can be private or in a util class)
	private Sort getSafeSort(String direction, String sortBy) {
	    Sort.Direction sortDir;
	    try {
	        sortDir = Sort.Direction.fromString(direction.toUpperCase());
	    } catch (IllegalArgumentException e) {
	        logger.warn("Invalid sort direction '{}', using ASC", direction);
	        sortDir = Sort.Direction.ASC;
	    }
	    return Sort.by(sortDir, sortBy);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<CylinderMaster> updateCylinderMaster(
	        @PathVariable int id,
	        @RequestBody CylinderMasterDTO cylinderMasterDTO,
	        @RequestHeader(value = "Authorization", required = false) String authHeader) {
		
		User user = extractUser(authHeader);
        assertChallanAccess(user);
	    
	    CylinderMaster updated = cylinderMasterService.updateCylinderMaster(id, cylinderMasterDTO);
	    return ResponseEntity.ok(updated);
	}
	
	@GetMapping("/getSrno")
    public ResponseEntity<List<Map<String, Object>>> getSrNos(
    		 @RequestParam(required = false) String cylinderName, @RequestParam(required = false) String srnoPart, @RequestHeader(value = "Authorization", required = false) String authHeader) {

		User user = extractUser(authHeader);
        assertChallanAccess(user);
        
        logger.info(cylinderName);
        logger.info(srnoPart);
		
        List<Map<String, Object>> srnos = cylinderMasterService.getSrNos( cylinderName, srnoPart);
        logger.info(srnos.toString());
        return ResponseEntity.ok(srnos);
    }
	
	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteCylinderMaster(
	        @PathVariable int id,
	        @RequestBody CylinderMasterDTO cylinderMasterDTO,@RequestHeader(value = "Authorization", required = false) String authHeader) {
	    
		User user = extractUser(authHeader);
        assertChallanAccess(user);
	    cylinderMasterService.deleteCylinderMaster(id);
	    return ResponseEntity.ok("Delete cylinder with id : "+id);
	}
}
	

