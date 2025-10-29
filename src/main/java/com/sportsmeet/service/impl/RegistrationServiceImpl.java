package com.sportsmeet.service.impl;

import com.sportsmeet.entity.Registration;
import com.sportsmeet.mapper.RegistrationMapper;
import com.sportsmeet.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {
    
    private final RegistrationMapper registrationMapper;
    
    @Override
    public List<Registration> getAllRegistrations() {
        return registrationMapper.selectAll();
    }
    
    @Override
    public Registration getRegistrationById(Long id) {
        return registrationMapper.selectById(id);
    }
    
    @Override
    public List<Registration> getRegistrationsByStudentId(Long studentId) {
        return registrationMapper.selectByStudentId(studentId);
    }
    
    @Override
    public List<Registration> getRegistrationsBySportId(Long sportId) {
        return registrationMapper.selectBySportId(sportId);
    }
    
    @Override
    public boolean registerSport(Registration registration) {
        return registrationMapper.insert(registration) > 0;
    }
    
    @Override
    public boolean updateRegistration(Registration registration) {
        return registrationMapper.update(registration) > 0;
    }
    
    @Override
    public boolean deleteRegistration(Long id) {
        return registrationMapper.delete(id) > 0;
    }
    
    @Override
    public List<Registration> getRegistrationDetails() {
        return registrationMapper.selectWithDetails();
    }
}
