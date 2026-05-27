package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.CommissionRequest;
import com.course.response.CommissionResponse;

@Service
public interface ICommissionService {
	
	CommissionResponse create(CommissionRequest request);

	CommissionResponse delete(Integer id);

    PaginationResponse<CommissionResponse> findAll(
            Pageable pageable,
            String keyword,
           
            Double percent,
         
            Integer accountId,
          
            Date createdAt,
            Date applicableDate
    );

    CommissionResponse findById(Integer id);

    CommissionResponse update(Integer id, CommissionRequest request);
	
}
