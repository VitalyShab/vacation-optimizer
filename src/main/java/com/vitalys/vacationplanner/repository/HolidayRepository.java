package com.vitalys.vacationplanner.repository;

import com.vitalys.vacationplanner.model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    List<Holiday> findByCountryCode(String countryCode);

    @Query("SELECT h FROM Holiday h WHERE h.countryCode = :countryCode AND YEAR(h.date) = :year")
    List<Holiday> findByCountryCodeAndYear(@Param("countryCode") String countryCode, @Param("year") int year);
}
