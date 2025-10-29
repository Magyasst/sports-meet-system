package com.sportsmeet.mapper;

import com.sportsmeet.entity.Registration;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface RegistrationMapper {
    List<Registration> selectAll();
    Registration selectById(Long id);
    List<Registration> selectByStudentId(Long studentId);
    List<Registration> selectBySportId(Long sportId);
    int insert(Registration registration);
    int update(Registration registration);
    int delete(Long id);
    int countBySportId(Long sportId);
    List<Registration> selectWithDetails();
}
