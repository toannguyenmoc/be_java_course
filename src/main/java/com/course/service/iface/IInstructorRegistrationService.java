package com.course.service.iface;

import com.course.enums.RegistrationStatus;
import com.course.model.InstructorRegistration;
import com.course.request.InstructorRegistrationRequest;
import com.course.response.InstructorRegistrationResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public interface IInstructorRegistrationService {
	public InstructorRegistration submitRegistration(Integer accountId, InstructorRegistrationRequest dto);
	public InstructorRegistrationResponse getMyRegistration(Integer accountId);
	public Page<InstructorRegistrationResponse> getRegistrationsForAdmin(RegistrationStatus status, Pageable pageable);
	public void processRegistration(Integer id, boolean isApproved, String reason);
}
