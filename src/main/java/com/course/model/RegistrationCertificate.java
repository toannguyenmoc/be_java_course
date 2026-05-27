package com.course.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "RegistrationCertificates")
public class RegistrationCertificate {
	 	@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer id;

	    @Column(columnDefinition = "nvarchar(255)")
	    private String name; // Tên bằng cấp

	    @Column(columnDefinition = "varchar(500)")
	    private String imageUrl; 
	    
	    @JsonIgnore
	    @ManyToOne
	    @JoinColumn(name = "certificateTypeId")
	    private CertificateType certificateType;

	    @JsonIgnore
	    @ManyToOne
	    @JoinColumn(name = "registration_id")
	    private InstructorRegistration instructorRegistration;
	    
	    
}