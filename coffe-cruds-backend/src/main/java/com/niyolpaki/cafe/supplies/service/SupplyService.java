package com.niyolpaki.cafe.supplies.service;

import com.niyolpaki.cafe.supplies.dto.PreparationMaterialRequest;
import com.niyolpaki.cafe.supplies.dto.PreparationMaterialView;
import com.niyolpaki.cafe.supplies.dto.SupplyPurchaseRequest;
import com.niyolpaki.cafe.supplies.dto.SupplyPurchaseView;

import java.util.List;

public interface SupplyService {

    List<SupplyPurchaseView> listPurchases();

    SupplyPurchaseView createPurchase(SupplyPurchaseRequest request);

    SupplyPurchaseView updatePurchase(Long id, SupplyPurchaseRequest request);

    void deletePurchase(Long id);

    List<PreparationMaterialView> listMaterials();

    PreparationMaterialView createMaterial(PreparationMaterialRequest request);

    PreparationMaterialView updateMaterial(Long id, PreparationMaterialRequest request);

    void deleteMaterial(Long id);
}
