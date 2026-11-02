package com.cws.carwarrantysystem.dao;

import com.cws.carwarrantysystem.entity.SurchargeRule;
import com.cws.carwarrantysystem.entity.WarrantyPlanEligibility;
import com.cws.carwarrantysystem.entity.WarrantyPurchase;
import com.cws.carwarrantysystem.entity.WarrantyPurchasePricing;
import com.cws.carwarrantysystem.enums.RuleType;

public interface WarrantyPurchaseDao {

    SurchargeRule getApplicableSurcharge(Integer vehicleTypeId , RuleType ruleType , Integer months, Integer kms);

    WarrantyPlanEligibility getWarrantyPlanEligibility(Integer vehicleTypeId,
                                                       Integer warrantyTypeId,
                                                       Integer warrantyPlanId);

    WarrantyPurchase saveWarrantyPurchase(WarrantyPurchase warrantyPurchase);

    SurchargeRule getSurchargeRuleById(Integer id);

    WarrantyPurchasePricing saveWarrantyPurchasePricing(WarrantyPurchasePricing pricing);
}
