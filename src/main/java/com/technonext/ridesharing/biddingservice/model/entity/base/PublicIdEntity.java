package com.technonext.ridesharing.biddingservice.model.entity.base;

import com.technonext.ridesharing.biddingservice.util.TsidGenerator;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@MappedSuperclass
public abstract class PublicIdEntity extends AuditableEntity {

    private String pid;

    @PrePersist
    public void assignPublicId() {
        if (this.pid == null) {
            this.pid = TsidGenerator.getInstance().generate();

        }
    }
}