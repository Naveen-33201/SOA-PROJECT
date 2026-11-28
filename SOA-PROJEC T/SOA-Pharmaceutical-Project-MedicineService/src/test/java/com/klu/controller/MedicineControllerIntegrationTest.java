package com.klu.controller;
import com.klu.entity.Medicine;
import com.klu.repository.MedicineRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class MedicineControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MedicineRepository medicineRepository;

    // Helper method
    private Medicine createMedicine() {
        Medicine medicine = new Medicine();
        medicine.setName("Test Medicine");
        medicine.setCategory("Pain Relief");
        medicine.setPrice(25.0);
        medicine.setStock(100);

        return medicineRepository.save(medicine);
    }

    // 1. Test adding medicine
    @Test
    void testAddMedicine() throws Exception {

        String json = """
            {
                "name": "Paracetamol",
                "category": "Pain Relief",
                "price": 25.0,
                "stock": 100
            }
            """;

        mockMvc.perform(post("/medicines")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Paracetamol"))
                .andExpect(jsonPath("$.stock").value(100));
    }

    // 2. Test getting all medicines
    @Test
    void testGetAllMedicines() throws Exception {

        createMedicine();

        mockMvc.perform(get("/medicines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0]").exists());
    }

    // 3. Test getting medicine by ID
    @Test
    void testGetMedicineById() throws Exception {

        Medicine medicine = createMedicine();

        mockMvc.perform(get("/medicines/" + medicine.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Medicine"))
                .andExpect(jsonPath("$.price").value(25.0));
    }

    // 4. Test updating medicine
    @Test
    void testUpdateMedicine() throws Exception {

        Medicine medicine = createMedicine();

        String json = """
            {
                "name": "Paracetamol 500mg",
                "category": "Pain Relief",
                "price": 30.0,
                "stock": 150
            }
            """;

        mockMvc.perform(put("/medicines/" + medicine.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Paracetamol 500mg"))
                .andExpect(jsonPath("$.price").value(30.0))
                .andExpect(jsonPath("$.stock").value(150));
    }

    // 5. Test reducing stock
    @Test
    void testReduceStock() throws Exception {

        Medicine medicine = createMedicine();

        mockMvc.perform(put("/medicines/" + medicine.getId()
                + "/reduce-stock?quantity=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(80));
    }

    // 6. Test deleting medicine
    @Test
    void testDeleteMedicine() throws Exception {

        Medicine medicine = createMedicine();

        mockMvc.perform(delete("/medicines/" + medicine.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Medicine deleted successfully"));
    }

    // 7. Test medicine not found
    @Test
    void testMedicineNotFound() throws Exception {

        mockMvc.perform(get("/medicines/999999"))
                .andExpect(status().isNotFound());
    }
}
