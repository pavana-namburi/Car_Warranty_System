package com.cws.carwarrantysystem.dao.impl;

import com.cws.carwarrantysystem.dao.WarrantyPurchaseDao;
import com.cws.carwarrantysystem.entity.SurchargeRule;
import com.cws.carwarrantysystem.entity.WarrantyPlanEligibility;
import com.cws.carwarrantysystem.entity.WarrantyPurchase;
import com.cws.carwarrantysystem.entity.WarrantyPurchasePricing;
import com.cws.carwarrantysystem.enums.RuleType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public class WarrantyPurchaseDaoImpl implements WarrantyPurchaseDao {

    @PersistenceContext
    private EntityManager entityManager;


    @Override
    @Transactional(readOnly = true)
    public SurchargeRule getApplicableSurcharge(
            Integer vehicleTypeId,
            RuleType ruleType,
            Integer months,
            Integer kms) {

        LocalDate today = LocalDate.now();

        TypedQuery<SurchargeRule> query = entityManager.createQuery(
                "SELECT s FROM SurchargeRule s WHERE " +
                        "s.vehicleType.id = :id AND " +
                        "s.ruleType = :ruleType AND " +

                        "(s.minVehicleMonths IS NULL OR s.minVehicleMonths <= :months) AND " +
                        "(s.maxVehicleMonths IS NULL OR s.maxVehicleMonths >= :months) AND " +

                        "(s.minKm IS NULL OR s.minKm <= :kms) AND " +
                        "(s.maxKm IS NULL OR s.maxKm >= :kms) AND " +

                        "s.isActive = true AND " +

                        "(s.effectiveFrom IS NULL OR s.effectiveFrom <= :today) AND " +
                        "(s.effectiveTo IS NULL OR s.effectiveTo >= :today)",

                SurchargeRule.class
        );

        query.setParameter("id", vehicleTypeId);
        query.setParameter("ruleType", ruleType);
        query.setParameter("months", months);
        query.setParameter("kms", kms);
        query.setParameter("today", today);

        List<SurchargeRule> result = query.getResultList();

        if (result.size() > 1) {
            throw new RuntimeException(
                    "Multiple applicable surcharge rules found. Check surcharge configuration."
            );
        }

        return result.isEmpty() ? null : result.get(0);
    }


    @Override
    @Transactional(readOnly = true)
    public WarrantyPlanEligibility getWarrantyPlanEligibility(
            Integer vehicleTypeId,
            Integer warrantyTypeId,
            Integer warrantyPlanId) {

        TypedQuery<WarrantyPlanEligibility> query =
                entityManager.createQuery(
                        "SELECT w FROM WarrantyPlanEligibility w " +
                                "WHERE w.vehicleType.id = :vehicleTypeId " +
                                "AND w.warrantyType.id = :warrantyTypeId " +
                                "AND w.extendedWarrantyPlan.id = :warrantyPlanId",
                        WarrantyPlanEligibility.class
                );

        query.setParameter("vehicleTypeId", vehicleTypeId);
        query.setParameter("warrantyTypeId", warrantyTypeId);
        query.setParameter("warrantyPlanId", warrantyPlanId);

        List<WarrantyPlanEligibility> result = query.getResultList();

        return result.isEmpty() ? null : result.get(0);
    }


    @Override
    @Transactional
    public WarrantyPurchase saveWarrantyPurchase(WarrantyPurchase warrantyPurchase){
        entityManager.persist(warrantyPurchase);
        return warrantyPurchase;
    }

    @Override
    @Transactional
    public SurchargeRule getSurchargeRuleById(Integer id){
        return entityManager.find(SurchargeRule.class,id);
    }

    @Override
    @Transactional
    public WarrantyPurchasePricing saveWarrantyPurchasePricing(WarrantyPurchasePricing pricing){
        entityManager.persist(pricing);
        return pricing;
    }
}
