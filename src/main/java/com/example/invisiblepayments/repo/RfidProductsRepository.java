//package com.cognizant.smartpay.repository;
package com.example.invisiblepayments.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.invisiblepayments.entity.RfidProducts;

//import com.cognizant.smartpay.entity.RfidProducts;

@Repository
public interface RfidProductsRepository extends JpaRepository<RfidProducts, Long> {
	
	RfidProducts findByRfidTag(String rfIdTag);

}
