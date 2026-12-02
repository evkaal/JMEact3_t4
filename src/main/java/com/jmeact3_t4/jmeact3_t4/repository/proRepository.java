package com.jmeact3_t4.jmeact3_t4.repository;

import com.jmeact3_t4.jmeact3_t4.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface proRepository extends JpaRepository<Producto, Long> {

}