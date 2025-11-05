package com.smartqueue.controller;
import com.smartqueue.model.Slot;
import com.smartqueue.model.Store;
import com.smartqueue.repository.SlotRepository;
import com.smartqueue.repository.StoreRepository;
import com.smartqueue.service.SlotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/manager/slots")
@CrossOrigin(origins = "http://localhost:3000")
public class SlotController {

    @Autowired
    private SlotService slotService;
    @Autowired
    private SlotRepository slotRepository;
    
    @Autowired
    private StoreRepository storeRepository;
    @PostMapping("/{storeId}/add")
    public ResponseEntity<Slot> addSlot(@PathVariable Long storeId, @RequestBody Slot slot) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new RuntimeException("Store not found"));
        slot.setStore(store);
        slot.setStatus("AVAILABLE");
        Slot saved = slotRepository.save(slot);
        return ResponseEntity.ok(saved);
    }


    @GetMapping("/{storeId}")
    public List<Slot> getSlots(@PathVariable Long storeId) {
        return slotService.getSlotsByStore(storeId);
    }

    @PutMapping("/{slotId}/status")
    public Slot updateSlotStatus(@PathVariable Long slotId, @RequestParam String status) {
        return slotService.updateSlotStatus(slotId, status);
    }

    @DeleteMapping("/{slotId}")
    public void deleteSlot(@PathVariable Long slotId) {
        slotService.deleteSlot(slotId);
    }
    
    @GetMapping("/available")
    public ResponseEntity<List<Slot>> getAvailableSlots(
            @RequestParam Long storeId,
            @RequestParam String date) {
        List<Slot> slots = slotService.getAvailableSlots(storeId, date);
        return ResponseEntity.ok(slots);
    }

}




