package com.klu.service;

import com.klu.entity.Medicine;
import com.klu.repository.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public Medicine addMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    public Medicine getMedicineById(Long id) {

        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine with ID " + id + " does not exist"
                ));
    }
    public Medicine updateMedicine(Long id, Medicine updatedMedicine) {

        Medicine existingMedicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Medicine with ID " + id + " does not exist"
                ));

        existingMedicine.setName(updatedMedicine.getName());
        existingMedicine.setCategory(updatedMedicine.getCategory());
        existingMedicine.setPrice(updatedMedicine.getPrice());
        existingMedicine.setStock(updatedMedicine.getStock());

        return medicineRepository.save(existingMedicine);
    }
    public Medicine reduceStock(Long id, int quantity) {

        Medicine medicine = medicineRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Medicine with ID " + id + " does not exist"
            ));

        if (quantity <= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Quantity must be greater than 0"
            );
        }

        if (quantity > medicine.getStock()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Insufficient stock for medicine " + medicine.getName()
            );
        }

        medicine.setStock(medicine.getStock() - quantity);

        return medicineRepository.save(medicine);
    }

    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }
}