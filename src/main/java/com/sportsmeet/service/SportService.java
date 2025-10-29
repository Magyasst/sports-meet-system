package com.sportsmeet.service;

import com.sportsmeet.entity.Sport;
import java.util.List;

public interface SportService {
    List<Sport> getAllSports();
    Sport getSportById(Long id);
    boolean addSport(Sport sport);
    boolean updateSport(Sport sport);
    boolean deleteSport(Long id);
    List<Sport> getSportsByType(String type);
}
