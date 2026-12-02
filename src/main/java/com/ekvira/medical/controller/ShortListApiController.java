package com.ekvira.medical.controller;

import com.ekvira.medical.model.ShortListItem;
import com.ekvira.medical.repository.ShortListItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/shortlist")
public class ShortListApiController {

    @Autowired
    private ShortListItemRepository shortListItemRepository;

    @GetMapping
    public ResponseEntity<List<ShortListItem>> getAllItems() {
        return ResponseEntity.ok(shortListItemRepository.findAllByOrderByIdDesc());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addItem(@RequestBody ShortListItem item) {
        if (item.getItemName() == null || item.getItemName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Item name is required"));
        }
        if (item.getTypeOption() == null || item.getTypeOption().isBlank()) {
            item.setTypeOption("Tablet");
        }
        item.setStatus("Pending");
        ShortListItem saved = shortListItemRepository.save(item);
        return ResponseEntity.ok(Map.of("success", true, "message", "Item added to short list!", "item", saved));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<?> acceptItem(@PathVariable Long id) {
        Optional<ShortListItem> itemOpt = shortListItemRepository.findById(id);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ShortListItem item = itemOpt.get();
        item.setStatus("Accepted");
        shortListItemRepository.save(item);
        return ResponseEntity.ok(Map.of("success", true, "message", "Item marked as Accepted for order!"));
    }

    @PutMapping("/{id}/edit")
    public ResponseEntity<?> editItem(@PathVariable Long id, @RequestBody ShortListItem updated) {
        Optional<ShortListItem> itemOpt = shortListItemRepository.findById(id);
        if (itemOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        ShortListItem item = itemOpt.get();
        item.setItemName(updated.getItemName());
        item.setTypeOption(updated.getTypeOption());
        item.setQuantity(updated.getQuantity());
        shortListItemRepository.save(item);
        return ResponseEntity.ok(Map.of("success", true, "message", "Item updated successfully!", "item", item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        shortListItemRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Item removed from short list."));
    }
}
