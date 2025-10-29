package com.sportsmeet.service;

import com.sportsmeet.entity.Registration;
import java.util.List;

public interface RegistrationService {
    List<Registration> getAllRegistrations();
    Registration getRegistrationById(Long id);
    List<Registration> getRegistrationsByStudentId(Long studentId);
    List<Registration> getRegistrationsBySportId(Long sportId);
    boolean registerSport(Registration registration);
    boolean updateRegistration(Registration registration);
    boolean deleteRegistration(Long id);
    List<Registration> getRegistrationDetails();
}
