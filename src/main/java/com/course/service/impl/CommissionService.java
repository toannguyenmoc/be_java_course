package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.CommissionMapper;
import com.course.model.Commission;
import com.course.payload.PaginationResponse;
import com.course.repository.CommissionRepository;
import com.course.request.CommissionRequest;
import com.course.response.CommissionResponse;
import com.course.service.filter.FCommissionService;
import com.course.service.iface.ICommissionService;

@Service
public class CommissionService implements ICommissionService {

    @Autowired
    private CommissionRepository commissionRepository;

    @Autowired
    private CommissionMapper commissionMapper;

    @Override
    public CommissionResponse create(CommissionRequest request) {
    	Commission commission = commissionMapper.toEntity(request);
        return commissionMapper.toResponse(commissionRepository.save(commission));
    }

    @Override
    public CommissionResponse delete(Integer id) {
    	CommissionResponse dto = findById(id);
    	commissionRepository.deleteById(id);
        return dto;
    }

    @Override
    public PaginationResponse<CommissionResponse> findAll(
            Pageable pageable,
            String keyword,
           Double commissionPercent,
           
            Integer accountId,
         
            Date createdAt,
            Date applicableDate
    ) {
        Specification<Commission> spec = FCommissionService.filterSpec(
                keyword,
 
                commissionPercent,
                
                createdAt,
                applicableDate,
                accountId
        );

        Page<Commission> pageResult = commissionRepository.findAll(spec, pageable);
        List<CommissionResponse> dtos = commissionMapper.toResponseList(pageResult.getContent());
        
        computeToDatesForPagination(dtos, pageResult);

        return PaginationResponse.<CommissionResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public CommissionResponse findById(Integer id) {
    	Commission commission = commissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return commissionMapper.toResponse(commission);
    }

    @Override
    public CommissionResponse update(Integer id, CommissionRequest request) {
        // đảm bảo tồn tại
        findById(id);
        Commission commission = commissionMapper.toEntity(request);
        commission.setId(id);
        return commissionMapper.toResponse(commissionRepository.save(commission));
    }
    
    private void computeToDatesForPagination(
            List<CommissionResponse> list,
            Page<Commission> pageResult
    ) {

        
        for (int i = 0; i < list.size(); i++) {

            CommissionResponse current = list.get(i);
            CommissionResponse next =
                    (i + 1 < list.size()) ? list.get(i + 1) : null;

            if (next != null && next.getApplicableDate() != null) {
              
                Date toDate = new Date(next.getApplicableDate().getTime());
                toDate.setTime(toDate.getTime() - 1  * 1000);
                current.setToDate(toDate);
            }
        }

      
        CommissionResponse last = list.get(list.size() - 1);
        Commission lastEntity =
                pageResult.getContent().get(pageResult.getContent().size() - 1);

     
        if (!pageResult.isLast()) {

            Commission nextAfterPage =
                    commissionRepository
                            .findFirstByApplicableDateAfterOrderByApplicableDateAsc(
                                    lastEntity.getApplicableDate()
                            );

            if (nextAfterPage != null) {
                Date toDate = new Date(nextAfterPage.getApplicableDate().getTime());
                toDate.setTime(toDate.getTime() - 1 * 60 * 1000);
                last.setToDate(toDate);
                return;
            }
        }

       
        if (last.getApplicableDate() != null) {
            Date toDate = new Date(last.getApplicableDate().getTime());
            toDate.setTime(toDate.getTime() + 1 * 60 * 1000);
            last.setToDate(toDate);
        }
    }


}
