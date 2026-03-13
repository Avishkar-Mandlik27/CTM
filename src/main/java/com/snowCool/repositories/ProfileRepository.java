package com.snowCool.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.snowCool.model.Profile;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, Integer > {
	
}

