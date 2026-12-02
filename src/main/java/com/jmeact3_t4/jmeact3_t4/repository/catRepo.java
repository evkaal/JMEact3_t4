package com.jmeact3_t4.jmeact3_t4.repository;

import com.jmeact3_t4.jmeact3_t4.entity.categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository 
public  interface catRepo extends JpaRepository<categoria, Long>{

    
}
