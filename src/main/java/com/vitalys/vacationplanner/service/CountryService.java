package com.vitalys.vacationplanner.service;

import com.vitalys.vacationplanner.model.Country;
import com.vitalys.vacationplanner.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CountryService {

    private final CountryRepository countryRepository;

    public List<Country> findAll() {
        return countryRepository.findAll();
    }

    public Optional<Country> findByCode(String code) {
        return countryRepository.findByCode(code);
    }

    @Transactional
    public Country save(Country country) {
        return countryRepository.save(country);
    }
}
