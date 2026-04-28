package com.enterprise.event.controller;

import com.enterprise.event.entity.Material;
import com.enterprise.event.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/materials")
@CrossOrigin(origins = "http://localhost:3004")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @GetMapping
    public List<Material> getAllMaterials() {
        return materialService.getAllMaterials();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Material> getMaterialById(@PathVariable Long id) {
        Material material = materialService.getMaterialById(id);
        if (material == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(material);
    }

    @GetMapping("/event/{eventId}")
    public List<Material> getMaterialsByEventId(@PathVariable Long eventId) {
        return materialService.getMaterialsByEventId(eventId);
    }

    @GetMapping("/type/{type}")
    public List<Material> getMaterialsByType(@PathVariable Material.MaterialType type) {
        return materialService.getMaterialsByType(type);
    }

    @GetMapping("/status/{status}")
    public List<Material> getMaterialsByStatus(@PathVariable Material.MaterialStatus status) {
        return materialService.getMaterialsByStatus(status);
    }

    @PostMapping
    public Material createMaterial(@RequestBody Material material) {
        return materialService.createMaterial(material);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Material> updateMaterial(@PathVariable Long id, @RequestBody Material material) {
        Material updated = materialService.updateMaterial(id, material);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteMaterial(@PathVariable Long id) {
        boolean deleted = materialService.deleteMaterial(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", deleted);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Material> updateStatus(@PathVariable Long id, @RequestBody Map<String, Material.MaterialStatus> body) {
        Material updated = materialService.updateStatus(id, body.get("status"));
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/event/{eventId}/catering")
    public List<Material> getCateringMaterials(@PathVariable Long eventId) {
        return materialService.getCateringMaterials(eventId);
    }

    @GetMapping("/event/{eventId}/venue")
    public List<Material> getVenueMaterials(@PathVariable Long eventId) {
        return materialService.getVenueMaterials(eventId);
    }

    @GetMapping("/event/{eventId}/gift")
    public List<Material> getGiftMaterials(@PathVariable Long eventId) {
        return materialService.getGiftMaterials(eventId);
    }

    @GetMapping("/event/{eventId}/equipment")
    public List<Material> getEquipmentMaterials(@PathVariable Long eventId) {
        return materialService.getEquipmentMaterials(eventId);
    }

    @GetMapping("/event/{eventId}/catering-cost/{checkInCount}")
    public ResponseEntity<Map<String, BigDecimal>> calculateCateringCost(@PathVariable Long eventId, @PathVariable int checkInCount) {
        BigDecimal cost = materialService.calculateCateringCostByCheckIn(eventId, checkInCount);
        Map<String, BigDecimal> result = new HashMap<>();
        result.put("cateringCost", cost);
        return ResponseEntity.ok(result);
    }
}
