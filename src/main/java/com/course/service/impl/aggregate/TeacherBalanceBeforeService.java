package com.course.service.impl.aggregate;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TeacherBalanceBeforeService {

	@Autowired
	private JdbcTemplate jdbc;

	public Optional<Double> getTeacherBalanceBefore30Days(int accountId) {
		String sql = "EXEC sp_TeacherBalanceBefore30Days ?";
		List<Double> results = jdbc.query(sql, 
					ps -> ps.setInt(1, accountId), 
					(rs, rowNum) -> rs.getDouble(1));
		
		return results.stream().findFirst();
	}
}
