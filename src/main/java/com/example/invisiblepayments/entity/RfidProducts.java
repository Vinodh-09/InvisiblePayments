package com.example.invisiblepayments.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "rfid_tags")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RfidProducts {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rfid_id")
    private Long id;

  
    @Column(name = "rfid_tag")
    private String rfidTag;

  
    @Column(name = "product_id")
    private Long productId;

  
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;


    @Column(name = "is_active")
    private Boolean isActive;


    @Column(name = "last_scanned_at")
    private LocalDateTime lastScannedAt;


    @Column(name = "scan_count")
    private Integer scanCount;
}
