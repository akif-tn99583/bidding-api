//package com.technonext.ridesharing.biddingservice.model.entity.base;
//
//import lombok.EqualsAndHashCode;
//import lombok.Getter;
//import lombok.Setter;
//import org.springframework.data.annotation.CreatedBy;
//import org.springframework.data.annotation.CreatedDate;
//import org.springframework.data.annotation.LastModifiedBy;
//import org.springframework.data.annotation.LastModifiedDate;
//import org.springframework.data.cassandra.core.mapping.Column;
//
//import java.time.Instant;
//
//@Getter
//@Setter
//@EqualsAndHashCode
//public abstract class CassandraAuditableEntity {
//
//    @CreatedBy
//    @Column("created_by")
//    private String createdBy;
//
//    @CreatedDate
//    @Column("created_at")
//    private Instant createdAt;
//
//    @LastModifiedBy
//    @Column("updated_by")
//    private String updatedBy;
//
//    @LastModifiedDate
//    @Column("updated_at")
//    private Instant updatedAt;
//}
