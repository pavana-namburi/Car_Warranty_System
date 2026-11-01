package com.cws.carwarrantysystem.dao.impl;

import com.cws.carwarrantysystem.dao.VehicleDao;
import com.cws.carwarrantysystem.entity.VehicleBasicWarranty;
import com.cws.carwarrantysystem.entity.VehicleDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class VehicleDaoImpl implements VehicleDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Boolean vehicleDetailsExistByRegNum(String num){

        TypedQuery<VehicleDetails> query = entityManager.createQuery(
                "SELECT v FROM VehicleDetails v WHERE v.registrationNumber = :num", VehicleDetails.class);

        query.setParameter("num",num);

        VehicleDetails vehicleDetails = query.getResultStream().findFirst().orElse(null);

        return vehicleDetails != null;
    }

    @Override
    @Transactional
    public VehicleDetails saveVehicleDetails(VehicleDetails vehicleDetails){
        entityManager.persist(vehicleDetails);
        return vehicleDetails;
    }

    @Override
    @Transactional
    public VehicleBasicWarranty saveVehicleBasicWarranty(VehicleBasicWarranty vehicleBasicWarranty){
        entityManager.persist(vehicleBasicWarranty);
        return vehicleBasicWarranty;
    }

    @Override
    @Transactional
    public VehicleDetails getVehicleDetailsById(Integer id){
        return entityManager.find(VehicleDetails.class , id);
    }

}
