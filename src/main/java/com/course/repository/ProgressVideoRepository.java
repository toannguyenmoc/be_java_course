package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.ProgressVideo;

public interface ProgressVideoRepository extends JpaRepository<ProgressVideo, Integer>, JpaSpecificationExecutor<ProgressVideo> {

}
