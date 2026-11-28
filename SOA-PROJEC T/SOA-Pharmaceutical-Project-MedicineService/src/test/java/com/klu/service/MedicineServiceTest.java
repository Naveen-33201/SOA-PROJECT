
package com.klu.service;

import com.klu.entity.Medicine;
import com.klu.repository.MedicineRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {

    @Mock
    private MedicineRepository medicineRepository;

    @InjectMocks
    private MedicineService medicineService;

    // Create sample medicine
    private Medicine createMedicine() {
        Medicine medicine = new Medicine();
        medicine.setId(1L);
        medicine.setName("Paracetamol");
        medicine.setCategory("Pain Relief");
        medicine.setPrice(25.0);
        medicine.setStock(100);
        return medicine;
    }

    // 1. Test adding medicine
    @Test
    void testAddMedicine() {

        Medicine medicine = createMedicine();

        when(medicineRepository.save(medicine)).thenReturn(medicine);

        Medicine result = medicineService.addMedicine(medicine);

        assertNotNull(result);
        assertEquals("Paracetamol", result.getName());

        verify(medicineRepository).save(medicine);
    }

    // 2. Test getting all medicines
    @Test
    void testGetAllMedicines() {

        List<Medicine> medicines =
                Arrays.asList(createMedicine(), createMedicine());

        when(medicineRepository.findAll()).thenReturn(medicines);

        List<Medicine> result = medicineService.getAllMedicines();

        assertEquals(2, result.size());

        verify(medicineRepository).findAll();
    }

    // 3. Test getting medicine by ID
    @Test
    void testGetMedicineById() {

        Medicine medicine = createMedicine();

        when(medicineRepository.findById(1L))
                .thenReturn(Optional.of(medicine));

        Medicine result = medicineService.getMedicineById(1L);

        assertEquals("Paracetamol", result.getName());
        assertEquals(100, result.getStock());
    }

    // 4. Test medicine not found
    @Test
    void testGetMedicineByIdNotFound() {

        when(medicineRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> medicineService.getMedicineById(10L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    // 5. Test updating medicine
    @Test
    void testUpdateMedicine() {

        Medicine existing = createMedicine();

        Medicine updated = createMedicine();
        updated.setName("Paracetamol 500mg");
        updated.setPrice(30.0);
        updated.setStock(150);

        when(medicineRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(medicineRepository.save(existing)).thenReturn(existing);

        Medicine result = medicineService.updateMedicine(1L, updated);

        assertEquals("Paracetamol 500mg", result.getName());
        assertEquals(30.0, result.getPrice());
        assertEquals(150, result.getStock());
    }

    // 6. Test reducing stock
    @Test
    void testReduceStock() {

        Medicine medicine = createMedicine();

        when(medicineRepository.findById(1L))
                .thenReturn(Optional.of(medicine));

        when(medicineRepository.save(medicine)).thenReturn(medicine);

        Medicine result = medicineService.reduceStock(1L, 20);

        assertEquals(80, result.getStock());
    }

    // 7. Test invalid quantity
    @Test
    void testReduceStockInvalidQuantity() {

        Medicine medicine = createMedicine();

        when(medicineRepository.findById(1L))
                .thenReturn(Optional.of(medicine));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> medicineService.reduceStock(1L, 0));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(medicineRepository, never()).save(any());
    }

    // 8. Test insufficient stock
    @Test
    void testReduceStockInsufficientStock() {

        Medicine medicine = createMedicine();

        when(medicineRepository.findById(1L))
                .thenReturn(Optional.of(medicine));

        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class,
                        () -> medicineService.reduceStock(1L, 150));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(medicineRepository, never()).save(any());
    }

    // 9. Test deleting medicine
    @Test
    void testDeleteMedicine() {

        medicineService.deleteMedicine(1L);

        verify(medicineRepository).deleteById(1L);
    }
}
