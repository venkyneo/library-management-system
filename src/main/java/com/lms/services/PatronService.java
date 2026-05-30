package com.lms.services;

import com.lms.models.Patron;
import com.lms.repository.PatronRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class PatronService {

    private static final Logger logger = LoggerFactory.getLogger(PatronService.class);

    private final PatronRepository patronRepository;

    public PatronService(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
    }

    public void registerPatron(Patron patron) {
        if (patronRepository.existsById(patron.getPatronId())) {
            throw new IllegalArgumentException(
                    "Patron already exists with id: " + patron.getPatronId());
        }
        patronRepository.add(patron);
        logger.info("Patron registered: [{}] id={}", patron.getName(), patron.getPatronId());
    }

    public void updatePatron(String patronId, String name, String email, String phone) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Patron not found: " + patronId));
        patron.setName(name);
        patron.setEmail(email);
        patron.setPhone(phone);
        patronRepository.update(patron);
        logger.info("Patron updated: id={}", patronId);
    }

    public Patron findByIdOrThrow(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Patron not found: " + patronId));
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }
}
