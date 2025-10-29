package com.sportsmeet.mapper;

import com.sportsmeet.entity.Sport;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SportMapper {
    List<Sport> selectAll();
    Sport selectById(Long id);
    int insert(Sport sport);
    int update(Sport sport);
    int delete(Long id);
    List<Sport> selectByType(String type);
}
