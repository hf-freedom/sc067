package com.enterprise.event.service;

import com.enterprise.event.entity.Material;
import com.enterprise.event.store.InMemoryStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialService {

    @Autowired
    private InMemoryStore inMemoryStore;

    @Autowired
    private EventService eventService;

    public List<Material> getAllMaterials() {
        return new ArrayList<>(inMemoryStore.getMaterials().values());
    }

    public Material getMaterialById(Long id) {
        return inMemoryStore.getMaterials().get(id);
    }

    public List<Material> getMaterialsByEventId(Long eventId) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> eventId.equals(m.getEventId()))
                .collect(Collectors.toList());
    }

    public List<Material> getMaterialsByType(Material.MaterialType type) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> m.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Material> getMaterialsByStatus(Material.MaterialStatus status) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> m.getStatus() == status)
                .collect(Collectors.toList());
    }

    public Material createMaterial(Material material) {
        material.setId(inMemoryStore.generateMaterialId());
        material.setCreatedAt(LocalDateTime.now());
        material.setUpdatedAt(LocalDateTime.now());
        material.setStatus(Material.MaterialStatus.PENDING);
        
        if (material.getUnitPrice() != null && material.getQuantity() != null) {
            material.setTotalPrice(material.getUnitPrice().multiply(new BigDecimal(material.getQuantity())));
        }
        
        inMemoryStore.getMaterials().put(material.getId(), material);
        return material;
    }

    public Material updateMaterial(Long id, Material updatedMaterial) {
        Material existing = inMemoryStore.getMaterials().get(id);
        if (existing == null) {
            return null;
        }
        
        existing.setName(updatedMaterial.getName());
        existing.setType(updatedMaterial.getType());
        existing.setUnitPrice(updatedMaterial.getUnitPrice());
        existing.setQuantity(updatedMaterial.getQuantity());
        existing.setSupplierId(updatedMaterial.getSupplierId());
        existing.setDescription(updatedMaterial.getDescription());
        
        if (existing.getUnitPrice() != null && existing.getQuantity() != null) {
            existing.setTotalPrice(existing.getUnitPrice().multiply(new BigDecimal(existing.getQuantity())));
        }
        
        existing.setUpdatedAt(LocalDateTime.now());
        
        if (existing.getEventId() != null) {
            eventService.recalculateBudgetOnSupplierQuoteChange(existing.getId());
        }
        
        return existing;
    }

    public Material updateStatus(Long materialId, Material.MaterialStatus status) {
        Material material = inMemoryStore.getMaterials().get(materialId);
        if (material == null) {
            return null;
        }
        
        material.setStatus(status);
        material.setUpdatedAt(LocalDateTime.now());
        
        return material;
    }

    public boolean deleteMaterial(Long id) {
        Material material = inMemoryStore.getMaterials().get(id);
        if (material == null) {
            return false;
        }
        
        if (material.getStatus() != Material.MaterialStatus.PENDING) {
            return false;
        }
        
        inMemoryStore.getMaterials().remove(id);
        return true;
    }

    public List<Material> getCateringMaterials(Long eventId) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> eventId.equals(m.getEventId()) && m.getType() == Material.MaterialType.CATERING)
                .collect(Collectors.toList());
    }

    public List<Material> getVenueMaterials(Long eventId) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> eventId.equals(m.getEventId()) && m.getType() == Material.MaterialType.VENUE)
                .collect(Collectors.toList());
    }

    public List<Material> getGiftMaterials(Long eventId) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> eventId.equals(m.getEventId()) && m.getType() == Material.MaterialType.GIFT)
                .collect(Collectors.toList());
    }

    public List<Material> getEquipmentMaterials(Long eventId) {
        return inMemoryStore.getMaterials().values().stream()
                .filter(m -> eventId.equals(m.getEventId()) && m.getType() == Material.MaterialType.EQUIPMENT)
                .collect(Collectors.toList());
    }

    public BigDecimal calculateCateringCostByCheckIn(Long eventId, int checkInCount) {
        List<Material> cateringMaterials = getCateringMaterials(eventId);
        BigDecimal totalCateringCost = BigDecimal.ZERO;
        
        for (Material material : cateringMaterials) {
            if (material.getUnitPrice() != null) {
                totalCateringCost = totalCateringCost.add(
                    material.getUnitPrice().multiply(new BigDecimal(checkInCount))
                );
            }
        }
        
        return totalCateringCost;
    }
}
