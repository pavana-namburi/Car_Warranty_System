package com.cws.carwarrantysystem.dao.impl;

import com.cws.carwarrantysystem.dao.WarrantyConfigurationDao;
import com.cws.carwarrantysystem.entity.BasicWarranty;
import com.cws.carwarrantysystem.entity.ExtendedWarrantyPlan;
import com.cws.carwarrantysystem.entity.VehicleType;
import com.cws.carwarrantysystem.entity.WarrantyType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class WarrantyConfigurationDaoImpl implements WarrantyConfigurationDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<VehicleType> getAllActiveVehicleTypes(){

        TypedQuery<VehicleType> query = entityManager.createQuery(
                "SELECT v FROM VehicleType v WHERE v.isActive = true",VehicleType.class);

        return query.getResultList();
    }

    @Override
    public List<WarrantyType> getAllActiveWarrantyTypes(){

        TypedQuery<WarrantyType> query = entityManager.createQuery(
                "SELECT w FROM WarrantyType w WHERE w.isActive = true", WarrantyType.class);

        return query.getResultList();
    }

    @Override
    public List<ExtendedWarrantyPlan> getAllActiveExtendedWarrantyPlans(){

        TypedQuery<ExtendedWarrantyPlan> query = entityManager.createQuery(
                "SELECT e FROM ExtendedWarrantyPlan e WHERE e.isActive = true", ExtendedWarrantyPlan.class);

        return query.getResultList();
    }

    @Override
    public VehicleType findVehicleTypeById(Integer id){
        return entityManager.find(VehicleType.class , id);
    }

    @Override
    public BasicWarranty getBasicWarrantyById(Integer id){
        return entityManager.find(BasicWarranty.class ,id);
    }

    @Override
    public ExtendedWarrantyPlan getExtendedWarrantyPlanById(Integer warrantyId){

        return entityManager.find(ExtendedWarrantyPlan.class,warrantyId);
    }

    @Override
    @Transactional
    public WarrantyType getWarrantyTypeById(Integer id){
        return entityManager.find(WarrantyType.class , id);
    }
}
