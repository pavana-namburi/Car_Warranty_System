package com.cws.carwarrantysystem.dao.impl;

import com.cws.carwarrantysystem.entity.VehicleType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class WarrantyConfigurationDaoImpl {

    @PersistenceContext
    private EntityManager entityManager;

    public List<VehicleType> getAllActiveVehicles(){

        TypedQuery<VehicleType> query = entityManager.createQuery(
                "SELECT v FROM VehicleType v WHERE v.isActive = true",VehicleType.class);

        return query.getResultList();
    }
}
