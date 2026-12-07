package com.niyolpaki.cafe.supplies.service;

import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.supplies.dao.PreparationMaterialRepository;
import com.niyolpaki.cafe.supplies.dao.SupplyPurchaseRepository;
import com.niyolpaki.cafe.supplies.dto.PreparationMaterialRequest;
import com.niyolpaki.cafe.supplies.dto.PreparationMaterialView;
import com.niyolpaki.cafe.supplies.dto.SupplyPurchaseRequest;
import com.niyolpaki.cafe.supplies.dto.SupplyPurchaseView;
import com.niyolpaki.cafe.supplies.entity.PreparationMaterial;
import com.niyolpaki.cafe.supplies.entity.SupplyPurchase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplyServiceImpl implements SupplyService {

    private final SupplyPurchaseRepository purchases;
    private final PreparationMaterialRepository materials;

    public SupplyServiceImpl(SupplyPurchaseRepository purchases, PreparationMaterialRepository materials) {
        this.purchases = purchases;
        this.materials = materials;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplyPurchaseView> listPurchases() {
        return purchases.findAllByOrderByPurchasedOnDescIdDesc().stream().map(this::toView).toList();
    }

    @Override
    @Transactional
    public SupplyPurchaseView createPurchase(SupplyPurchaseRequest request) {
        SupplyPurchase purchase = new SupplyPurchase();
        apply(purchase, request);
        return toView(purchases.save(purchase));
    }

    @Override
    @Transactional
    public SupplyPurchaseView updatePurchase(Long id, SupplyPurchaseRequest request) {
        SupplyPurchase purchase = purchases.findById(id)
                .orElseThrow(() -> new HandledException("COMPRA_NO_ENCONTRADA", "La compra no existe"));
        apply(purchase, request);
        return toView(purchase);
    }

    @Override
    @Transactional
    public void deletePurchase(Long id) {
        if (!purchases.existsById(id)) {
            throw new HandledException("COMPRA_NO_ENCONTRADA", "La compra no existe");
        }
        purchases.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PreparationMaterialView> listMaterials() {
        return materials.findAllByOrderByCategoryAscNameAsc().stream().map(this::toView).toList();
    }

    @Override
    @Transactional
    public PreparationMaterialView createMaterial(PreparationMaterialRequest request) {
        String code = request.code().trim();
        materials.findByCode(code).ifPresent(existing -> {
            throw new HandledException("MATERIAL_DUPLICADO", "Ya existe un material con la clave " + code);
        });
        PreparationMaterial material = new PreparationMaterial();
        apply(material, request);
        return toView(materials.save(material));
    }

    @Override
    @Transactional
    public PreparationMaterialView updateMaterial(Long id, PreparationMaterialRequest request) {
        PreparationMaterial material = materials.findById(id)
                .orElseThrow(() -> new HandledException("MATERIAL_NO_ENCONTRADO", "El material no existe"));
        if (materials.existsByCodeAndIdNot(request.code().trim(), id)) {
            throw new HandledException("MATERIAL_DUPLICADO", "Ya existe un material con la clave " + request.code());
        }
        apply(material, request);
        return toView(material);
    }

    @Override
    @Transactional
    public void deleteMaterial(Long id) {
        if (!materials.existsById(id)) {
            throw new HandledException("MATERIAL_NO_ENCONTRADO", "El material no existe");
        }
        materials.deleteById(id);
    }

    private void apply(SupplyPurchase purchase, SupplyPurchaseRequest request) {
        purchase.setPackQuantity(request.packQuantity());
        purchase.setDescription(request.description().trim());
        purchase.setCategory(request.category().trim());
        purchase.setUnitCost(request.unitCost());
        purchase.setAmount(request.amount());
        purchase.setPurchasedOn(request.purchasedOn());
        purchase.setStoreName(request.storeName().trim());
        String note = request.discountNote() == null ? null : request.discountNote().trim();
        purchase.setDiscountNote(note == null || note.isEmpty() ? null : note);
        purchase.setFinalCost(request.finalCost());
        purchase.setRealPrice(request.realPrice());
        purchase.setPieces(request.pieces());
        purchase.setPieceCost(request.pieceCost());
    }

    private void apply(PreparationMaterial material, PreparationMaterialRequest request) {
        material.setCode(request.code().trim());
        material.setName(request.name().trim());
        material.setCategory(request.category().trim());
        material.setPurchaseUnit(request.purchaseUnit().trim());
        material.setPurchaseAmount(request.purchaseAmount());
        material.setPurchasePrice(request.purchasePrice());
        material.setUsageCost(request.usageCost());
        material.setUsageUnit(request.usageUnit().trim());
    }

    private SupplyPurchaseView toView(SupplyPurchase purchase) {
        return new SupplyPurchaseView(
                purchase.getId(),
                purchase.getPackQuantity(),
                purchase.getDescription(),
                purchase.getCategory(),
                purchase.getUnitCost(),
                purchase.getAmount(),
                purchase.getPurchasedOn(),
                purchase.getStoreName(),
                purchase.getDiscountNote(),
                purchase.getFinalCost(),
                purchase.getRealPrice(),
                purchase.getPieces(),
                purchase.getPieceCost()
        );
    }

    private PreparationMaterialView toView(PreparationMaterial material) {
        return new PreparationMaterialView(
                material.getId(),
                material.getCode(),
                material.getName(),
                material.getCategory(),
                material.getPurchaseUnit(),
                material.getPurchaseAmount(),
                material.getPurchasePrice(),
                material.getUsageCost(),
                material.getUsageUnit()
        );
    }
}
