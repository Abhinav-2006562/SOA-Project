package com.klu.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klu.entity.Product;
@Repository
public interface ProductRepo extends JpaRepository<Product, Long>{

}
