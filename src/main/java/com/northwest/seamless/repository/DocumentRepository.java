package com.northwest.seamless.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.northwest.seamless.entity.hris.Documents;

@Repository 
public interface DocumentRepository extends JpaRepository<Documents, Integer>{
    List<Documents> findByStaffId(String staffId);

}
