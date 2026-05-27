package com.course.service.impl;

import com.course.enums.RegistrationStatus;
import com.course.exception.BadRequestException;
import com.course.model.*;
import com.course.repository.*;
import com.course.request.InstructorRegistrationRequest;
import com.course.response.InstructorRegistrationResponse;
import com.course.service.EmailService;
import com.course.service.TempImageService;
import com.course.service.iface.IInstructorRegistrationService;
import com.course.util.S3Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class InstructorRegistrationService implements IInstructorRegistrationService {
	private final InstructorRegistrationRepository registrationRepo;
	private final AccountRepository accountRepo;
	private final RoleRepository roleRepo;
	private final EmailService emailService;
	private final TempImageService tempImageService;
	private final S3Util s3Util;

	private static final String PUBLIC_PREFIX = "https://my-course-image.s3.ap-southeast-1.amazonaws.com/images/public/";

	/**
	 * Nếu incomingImage là public
	 * URL → giữ nguyên ảnh cũ. - Nếu incomingImage có giá trị và không phải public
	 * URL → confirm sang PUBLIC và cập nhật key, xóa ảnh cũ. - Nếu incomingImage
	 * rỗng → giữ nguyên ảnh cũ.
	 */
	private String updateImageLikeAccount(Integer ownerId, String oldImageKey, String incomingImage) {
		boolean isPublicUrl = incomingImage != null && incomingImage.startsWith(PUBLIC_PREFIX);
		boolean shouldUpdateImage = incomingImage != null && !incomingImage.isBlank() && !isPublicUrl;

		if (shouldUpdateImage) {
			try {
				String officialKey = tempImageService.confirmImage(String.valueOf(ownerId), incomingImage,
						TempImageService.Visibility.PUBLIC);

				if (officialKey != null && !officialKey.isBlank()) {
					if (oldImageKey != null && !oldImageKey.isEmpty()) {
						s3Util.deleteFile(oldImageKey);
						log.info("Đã xóa ảnh cũ trên S3: {}", oldImageKey);
					}
					return officialKey;
				} else {
					log.warn("Confirm ảnh trả về key rỗng/null, giữ nguyên ảnh cũ.");
					return oldImageKey;
				}
			} catch (Exception e) {
				log.error("Lỗi xử lý ảnh: {}", e.getMessage());
				return oldImageKey;
			}
		} else {
			log.info("Giữ nguyên ảnh cũ, không xử lý lại.");
			return oldImageKey;
		}
	}

	@Override
	@Transactional
	public InstructorRegistration submitRegistration(Integer accountId, InstructorRegistrationRequest dto) {
	    Account account = accountRepo.findById(accountId)
	            .orElseThrow(() -> new RuntimeException("Account not found"));

	    InstructorRegistration reg = registrationRepo.findByAccountId(accountId).orElse(new InstructorRegistration());

	    if (dto.getCertificates() == null || dto.getCertificates().isEmpty()) {
	        throw new RuntimeException("Phải có ít nhất một bằng cấp chuyên môn.");
	    }
	    
	    boolean isNewIdCard = (reg.getIdCardNumber() == null || reg.getIdCardNumber().isBlank());
	    boolean idCardChanged = !dto.getIdCardNumber().equals(reg.getIdCardNumber());

	    if (isNewIdCard || idCardChanged) {
	        if (registrationRepo.existsByIdCardNumber(dto.getIdCardNumber())) {
	            throw new BadRequestException("Số CCCD đã được sử dụng bởi một tài khoản khác.");
	        }
	    }


	    // Map thông tin cơ bản
	    reg.setAccount(account);
	    reg.setPhone(dto.getPhone());
	    reg.setFullname(dto.getFullname());
	    reg.setIdCardNumber(dto.getIdCardNumber());
	    reg.setAddress(dto.getAddress());
	    reg.setStatus(RegistrationStatus.PENDING);

	    // Ảnh CMND/CCCD
	    reg.setFrontIdCardUrl(updateImageLikeAccount(accountId, reg.getFrontIdCardUrl(), dto.getFrontIdCardUrl()));
	    reg.setBackIdCardUrl(updateImageLikeAccount(accountId, reg.getBackIdCardUrl(), dto.getBackIdCardUrl()));

	    // Certificates
	    if (reg.getCertificates() == null) {
	        reg.setCertificates(new ArrayList<>());
	    }

	    // Map cũ theo id
	    var oldCertMap = reg.getCertificates().stream()
	            .filter(c -> c.getId() != null)
	            .collect(java.util.stream.Collectors.toMap(RegistrationCertificate::getId, c -> c));

	    // Danh sách mới
	    var newCerts = new ArrayList<RegistrationCertificate>();

	    for (InstructorRegistrationRequest.CertificateDTO certDto : dto.getCertificates()) {
	        RegistrationCertificate cert;
	        String oldImage = null;

	        if (certDto.getId() != null && oldCertMap.containsKey(certDto.getId())) {
	            // update chứng chỉ cũ
	            cert = oldCertMap.get(certDto.getId());
	            oldImage = cert.getImageUrl();
	        } else {
	            // thêm mới
	            cert = new RegistrationCertificate();
	            cert.setInstructorRegistration(reg);
	        }

	        cert.setName(certDto.getName());
	        cert.setImageUrl(updateImageLikeAccount(accountId, oldImage, certDto.getImageUrl()));

	        newCerts.add(cert);
	    }

	    // replace danh sách
	    reg.getCertificates().clear();
	    reg.getCertificates().addAll(newCerts);

	    return registrationRepo.save(reg);
	}



	@Override
	public Page<InstructorRegistrationResponse> getRegistrationsForAdmin(RegistrationStatus status, Pageable pageable) {
		Page<InstructorRegistration> pageResult = (status != null) ? registrationRepo.findByStatus(status, pageable)
				: registrationRepo.findAll(pageable);
		return pageResult.map(this::mapToResponse);
	}

	@Override
	public InstructorRegistrationResponse getMyRegistration(Integer accountId) {
		return registrationRepo.findByAccountId(accountId).map(this::mapToResponse).orElse(null);
	}

	private String safePresignedUrl(String key) {
		if (key == null || key.isBlank()) {
			return null;
		}
		try {
			return s3Util.generatePresignedGetUrl(key).toString(); // URL private tạm
		} catch (Exception e) {
			log.error("Error generating presigned url for key [{}]: {}", key, e.getMessage());
			return null;
		}
	}

	private InstructorRegistrationResponse mapToResponse(InstructorRegistration entity) {
		return InstructorRegistrationResponse.builder().id(entity.getId()).status(entity.getStatus())
				.rejectionReason(entity.getRejectionReason()).createdAt(entity.getCreatedAt())
				.email(entity.getAccount().getEmail()).avatar(safePresignedUrl(entity.getAccount().getAvatarUrl()))
				.fullname(entity.getFullname()).phone(entity.getPhone()).idCardNumber(entity.getIdCardNumber())
				.address(entity.getAddress()).frontIdCardUrl(safePresignedUrl(entity.getFrontIdCardUrl()))
				.backIdCardUrl(safePresignedUrl(entity.getBackIdCardUrl()))
				.certificates(entity.getCertificates().stream()
						.map(cert -> InstructorRegistrationResponse.CertificateResponse.builder().id(cert.getId())
								.name(cert.getName()).imageUrl(safePresignedUrl(cert.getImageUrl())).build())
						.toList())
				.build();
	}

	@Override
	@Transactional
	public void processRegistration(Integer id, boolean isApproved, String reason) {
		InstructorRegistration reg = registrationRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đăng ký"));

		if (isApproved) {
			reg.setStatus(RegistrationStatus.APPROVED);

			Account account = reg.getAccount();
			Role teacherRole = roleRepo.findById(2)
					.orElseThrow(() -> new RuntimeException("Không tìm thấy Role Teacher (ID=2)"));

			account.setRole(teacherRole);
			accountRepo.save(account);

			emailService.sendApprovalEmail(account.getEmail(), account.getFullname());
		} else {
			reg.setStatus(RegistrationStatus.REJECTED);
			reg.setRejectionReason(reason);

			emailService.sendRejectionEmail(reg.getAccount().getEmail(), reg.getAccount().getFullname(), reason);
		}

		registrationRepo.save(reg);
	}
}