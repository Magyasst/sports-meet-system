package com.sportsmeet.service.impl;

import com.sportsmeet.entity.Sport;
import com.sportsmeet.mapper.SportMapper;
import com.sportsmeet.service.SportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SportServiceImpl implements SportService {
    
    private final SportMapper sportMapper;
    
    @Override
    public List<Sport> getAllSports() {
        return sportMapper.selectAll();
    }
    
    @Override
    public Sport getSportById(Long id) {
        return sportMapper.selectById(id);
    }
    
    @Override
    public boolean addSport(Sport sport) {
        return sportMapper.insert(sport) > 0;
    }
    
    @Override
    public boolean updateSport(Sport sport) {
        return sportMapper.update(sport) > 0;
    }
    
    @Override
    public boolean deleteSport(Long id) {
        return sportMapper.delete(id) > 0;
    }
    
    @Override
    public List<Sport> getSportsByType(String type) {
        return sportMapper.selectByType(type);
    }
}
