package com.course.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.course.enums.CourseApprovalStatus;
import com.course.exception.BadRequestException;
import com.course.exception.ResourceNotFoundException;
import com.course.mapper.ChapterMapper;
import com.course.mapper.CourseMapper;
import com.course.mapper.aggregate.CourseAggregateMapper;
import com.course.mapper.aggregate.CourseFirstMapper;
import com.course.model.Account;
import com.course.model.Answer;
import com.course.model.Category;
import com.course.model.Chapter;
import com.course.model.Course;
import com.course.model.DiscountCourse;
import com.course.model.Lesson;
import com.course.model.Question;
import com.course.model.Quiz;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountRepository;
import com.course.repository.CategoryRepository;
import com.course.repository.ChapterRepository;
import com.course.repository.CourseRepository;
import com.course.repository.LessonRepository;
import com.course.repository.QuizRepository;
import com.course.request.ApproveCourseRequest;
import com.course.request.BlockCourseRequest;
import com.course.request.CourseFirstRequest;
import com.course.request.CourseRequest;
import com.course.request.DiscountDefaultRequest;
import com.course.response.ChapterResponse;
import com.course.response.CourseResponse;
import com.course.response.aggregate.CourseDetailsResponse;
import com.course.service.TempImageService;
import com.course.service.TempVideoService;
import com.course.service.filter.FCourseService;
import com.course.service.iface.ICourseService;
import com.course.service.impl.aggregate.SendMail;
import com.course.util.S3Util;
import com.course.util.SlugUtil;

import io.jsonwebtoken.lang.Collections;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService implements ICourseService {

	private final CourseRepository courseRepository;
	private final ChapterRepository chapterRepository;
	private final CategoryRepository categoryRepository;
	private final AccountRepository accountRepository;
	private final LessonRepository lessonRepository;
	private final ChapterService chapterService;
	private final CourseMapper courseMapper;
	private final CourseAggregateMapper courseAggregateMapper;
	private final CourseFirstMapper courseFirstMapper;
	private final TempImageService tempImageService;
	private final TempVideoService tempVideoService;
	private final S3Util s3Util;
	private final DiscountService discountService;
	private final ChapterMapper chapterMapper;
	private final QuizRepository quizRepository;
	private final SendMail sendMail;
	
	// ----------------------------
	@Override
	public boolean checkSlug(String slug, Integer categoryId) {
		if (slug == null || slug.trim().isEmpty() || categoryId == null) {
			return false;
		}
		String trimmedSlug = slug.trim();
		return !courseRepository.existsBySlugAndCategoryId(trimmedSlug, categoryId);
	}

	@Override
	public boolean checkSlugForUpdate(String slug, Integer courseId, Integer categoryId) {
		if (slug == null || slug.trim().isEmpty() || courseId == null || categoryId == null) {
			return false;
		}
		String trimmedSlug = slug.trim();
		return !courseRepository.existsBySlugAndCategoryIdAndIdNot(trimmedSlug, categoryId, courseId);
	}

	// ----------------------------
	@Override
	public CourseResponse create(CourseRequest request) {

		String slug = SlugUtil.generateUniqueSlug(request.getTitle(), courseRepository);

		Course course = courseMapper.toEntity(request);
		course.setSlug(slug);
		course.setActive(false);
		course.setCourseApprovalStatus(CourseApprovalStatus.DRAFT);

		Course savedCourse = courseRepository.save(course);

		// Xử lý ảnh tạm (nếu có)
		if (request.getFormId() != null && request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
			try {
				// Xác nhận ảnh tạm public/private
				@SuppressWarnings("unused")
				String officialKey = tempImageService.confirmImage(request.getFormId(), request.getImageUrl(),
						TempImageService.Visibility.PUBLIC);

				if (officialKey != null) {
					savedCourse.setImageUrl(officialKey);
					courseRepository.save(savedCourse);
				}
			} catch (Exception e) {
				System.err.println("Lỗi khi xác nhận ảnh tạm: " + e.getMessage());
			}
		}

		// tạo discount và discountCourse default
		DiscountDefaultRequest discountDefaultRequest = new DiscountDefaultRequest();
		discountDefaultRequest.setAccountId(request.getAccountId());
		discountDefaultRequest.setActive(true);
		discountDefaultRequest.setCourseId(course.getId());
		discountDefaultRequest.setDefaultDiscount(true);
		discountDefaultRequest.setDiscountPercent(0.0);
		discountDefaultRequest.setStartDate(null);
		discountDefaultRequest.setEndDate(null);

		discountService.createDefaultDiscount(discountDefaultRequest);

		return courseMapper.toResponse(savedCourse);
	}

	// ----------------------------
	@Override
	public CourseResponse update(Integer id, CourseRequest request) {
		// Lấy khóa học hiện tại
		Course existingCourse = getCourseEntityById(id);
		// CourseResponse courseResponse = findById(id);

		if (!existingCourse.getTitle().equalsIgnoreCase(request.getTitle())) {
			existingCourse.setSlug(SlugUtil.generateUniqueSlug(request.getTitle(), courseRepository));
		}

		// Check for duplicate slug within the same category
		// if (!checkSlugForUpdate(slug, id, request.getCategoryId())) {
		//
		// existingCourse.setSlug(SlugUtil.generateUniqueSlug(request.getTitle(),
		// courseRepository));
		// }

		// Xử lý ảnh
		String oldImageKey = existingCourse.getImageUrl();
		String incomingImage = request.getImageUrl();

		boolean isPresignedPublicUrl = incomingImage != null
				&& incomingImage.startsWith("https://my-course-image.s3.ap-southeast-1.amazonaws.com/images/public/");
		boolean shouldUpdateImage = incomingImage != null && !incomingImage.isBlank() && !isPresignedPublicUrl;

		if (shouldUpdateImage) {
			try {
				String officialKey = tempImageService.confirmImage(request.getFormId(), incomingImage,
						TempImageService.Visibility.PUBLIC);
				existingCourse.setImageUrl(officialKey);

				if (oldImageKey != null && !oldImageKey.isEmpty()) {
					s3Util.deleteFile(oldImageKey);
					log.info("Đã xóa ảnh cũ trên S3: {}", oldImageKey);
				}
			} catch (Exception e) {
				log.error("Lỗi xử lý ảnh khi cập nhật khóa học: {}", e.getMessage());
			}
		} else {
			log.info("Giữ nguyên ảnh cũ, không xử lý lại.");
		}

		// Cập nhật thủ công các trường còn lại
		existingCourse.setTitle(request.getTitle());
		// existingCourse.setSlug(request.getSlug());
		existingCourse.setShortDescription(request.getShortDescription());
		existingCourse.setDescription(request.getDescription());
		existingCourse.setPrice(request.getPrice());
		// existingCourse.setActive(request.isActive());

		// Gán Category entity
		Category category = categoryRepository.findById(request.getCategoryId())
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));
		existingCourse.setCategory(category);

		// Gán Account entity
		Account account = accountRepository.findById(request.getAccountId())
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
		existingCourse.setAccount(account);

		// Lưu và trả về kết quả
		Course savedCourse = courseRepository.save(existingCourse);
		return courseMapper.toResponse(savedCourse);
	}

	// ----------------------------
	@Override
	public CourseResponse delete(Integer id) {
		CourseResponse dto = findById(id);

		if (dto.getApprovalStatus() == 1 || dto.getApprovalStatus() == 2) {
			throw new AccessDeniedException("Không có đủ quyền hạn");
		}

		// Cập nhật trạng thái deleted thay vì xóa
		courseRepository.findById(id).ifPresent(course -> {
			course.setDeleted(true);
			courseRepository.save(course);
		});

		return dto;
	}

	// ----------------------------
	@Override
	public PaginationResponse<CourseResponse> findAll(Pageable pageable, String keyword, String title, String slug,
			Double minPrice, Double maxPrice, List<Integer> accountIds, List<Integer> categoryIds, Date createdAt,
			Date updatedAt, Boolean active, List<Integer> approvalStatus) {

		Specification<Course> spec = FCourseService.filterSpec(keyword, title, slug, minPrice, maxPrice, accountIds,
				categoryIds, createdAt, updatedAt, active, approvalStatus);

		Page<Course> pageResult = courseRepository.findAll(spec, pageable);
		List<Course> courses = pageResult.getContent();

		List<Integer> courseIds = courses.stream().map(Course::getId).toList();

		// Nếu không có khóa học nào thì trả về luôn
		if (courseIds.isEmpty()) {
			return PaginationResponse.<CourseResponse>builder().data(Collections.emptyList())
					.currentPage(pageResult.getNumber()).totalItems(pageResult.getTotalElements())
					.totalPages(pageResult.getTotalPages()).build();
		}

		// Gộp tất cả thống kê vào 1 truy vấn native
		List<Object[]> stats = courseRepository.getCourseStats(courseIds);

		// Map kết quả thống kê
		Map<Integer, Object[]> statsMap = stats.stream().collect(Collectors.toMap(row -> ((Number) row[0]).intValue(), // courseId
				row -> row));

		// Cache presigned URL theo imageUrl
		Map<String, String> presignedCache = new HashMap<>();

		List<CourseResponse> dtos = courseMapper.toResponseList(courses);
		dtos.forEach(dto -> {
			Object[] row = statsMap.get(dto.getId());
			if (row != null) {
				dto.setTotalStudents(((Number) row[1]).intValue());
				dto.setTotalChapters(((Number) row[2]).intValue());
				dto.setTotalLessons(((Number) row[3]).intValue());
				dto.setTotalQuizes(((Number) row[4]).intValue());
				dto.setAvgRating(((Number) row[5]).doubleValue());
			}

			if (dto.getImageUrl() != null) {
				dto.setImageUrl(presignedCache.computeIfAbsent(dto.getImageUrl(),
						key -> s3Util.generatePresignedGetUrl(key).toString()));
			}
		});

		return PaginationResponse.<CourseResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

	// ----------------------------
	@Override
	public CourseResponse findById(Integer id) {
		Course course = courseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found"));

		List<Object[]> result = courseRepository.getCourseStats(id);
		Object[] stats = result.get(0);

		int totalStudents = ((Number) stats[0]).intValue();
		int totalChapters = ((Number) stats[1]).intValue();
		int totalLessons = ((Number) stats[2]).intValue();
		int totalQuizes = ((Number) stats[3]).intValue();
		double avgRating = ((Number) stats[4]).doubleValue();

		// Map course → response
		CourseResponse response = courseMapper.toResponse(course);
		response.setTotalStudents(totalStudents);
		response.setTotalChapters(totalChapters);
		response.setTotalLessons(totalLessons);
		response.setTotalQuizes(totalQuizes);
		response.setAvgRating(avgRating);

		if (response.getImageUrl() != null) {
			response.setImageUrl(s3Util.generatePresignedGetUrl(response.getImageUrl()).toString()); // URL private tạm
		}

		return response;
	}

	public Course getCourseEntityById(Integer id) {
		return courseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
	}

	// ----------------------------
	@Override
	@Transactional(readOnly = true)
	public CourseDetailsResponse findDetailsById(Integer id) {
		Course course = courseRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found"));

		CompletableFuture<List<ChapterResponse>> chaptersFuture = CompletableFuture
				.supplyAsync(() -> chapterService.findByCourseId(id));
		try {
			CourseDetailsResponse response = courseAggregateMapper.toDetailsResponse(course);
			response.setChapters(chaptersFuture.get());
			return response;
		} catch (Exception e) {
			throw new RuntimeException("Error fetching course details", e);
		}
	}

	// ----------------------------
	@Override
	@Transactional
	public CourseResponse createFirstCourse(CourseFirstRequest request) {
		// if (!checkSlug(request.getSlug(), request.getCategoryId())) {
		// throw new DuplicateResourceException(
		// "Slug already exists in this category. Please choose a different one.");
		// }

		String slug = SlugUtil.generateUniqueSlug(request.getTitleCourse(), courseRepository);

		// Lưu course
		Course course = courseFirstMapper.toCourse(request);
		course.setActive(false);
		course.setSlug(slug);
		course.setCourseApprovalStatus(CourseApprovalStatus.DRAFT);
		course = courseRepository.save(course);

		// Lưu chapter
		Chapter chapter = courseFirstMapper.toChapter(request);
		chapter.setCourse(course);
		chapter = chapterRepository.save(chapter);

		// Lưu lesson
		Lesson lesson = courseFirstMapper.toLesson(request);
		lesson.setChapter(chapter);

		// Xử lý video tạm
		if (request.getVideoKey() != null && !request.getVideoKey().isEmpty()) {
			try {
				String officialKey = tempVideoService.convertTempKeyToOfficial(request.getVideoKey());
				lesson.setVideoKey(officialKey);
				tempVideoService.confirmVideo(request.getFormId(), request.getVideoKey());
			} catch (Exception e) {
				System.err.println("Lỗi khi xác nhận video tạm: " + e.getMessage());
			}
		}

		lesson = lessonRepository.save(lesson);

		// Xử lý ảnh tạm
		if (request.getFormId() != null && request.getImageUrl() != null && !request.getImageUrl().isBlank()) {
			try {
				String officialKey = tempImageService.confirmImage(request.getFormId(), request.getImageUrl(),
						TempImageService.Visibility.PUBLIC);
				course.setImageUrl(officialKey);
				courseRepository.save(course);
			} catch (Exception e) {
				System.err.println("Lỗi khi xác nhận ảnh tạm: " + e.getMessage());
			}
		}

		// Gắn lại quan hệ để map sang DTO
		chapter.setLessons(List.of(lesson));
		course.setChapters(List.of(chapter));

		// tạo discount và discountCourse default
		DiscountDefaultRequest discountDefaultRequest = new DiscountDefaultRequest();
		discountDefaultRequest.setAccountId(request.getAccountId());
		discountDefaultRequest.setActive(true);
		discountDefaultRequest.setCourseId(course.getId());
		discountDefaultRequest.setDefaultDiscount(true);
		discountDefaultRequest.setDiscountPercent(0.0);
		discountDefaultRequest.setStartDate(null);
		discountDefaultRequest.setEndDate(null);

		discountService.createDefaultDiscount(discountDefaultRequest);

		CourseResponse response = courseMapper.toResponse(course);
		response.setTotalChapters(1);
		response.setTotalStudents(0);

		return response;
	}

	@Override
	public CourseResponse approvalClient(Integer courseId, Integer approvalStatus) {
		Course course = courseRepository.findById(courseId)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));

		if (approvalStatus == null) {
			throw new BadRequestException("Approval status cannot be null");
		}

		CourseResponse courseResponse = findById(courseId);

		if (courseResponse.getTotalChapters() < 3 || courseResponse.getTotalLessons() < 6
				|| courseResponse.getTotalQuizes() < 1) {
			throw new BadRequestException(
					"Khóa học phải ít nhất có 3 chương, 6 bài học và 1 bài quiz mới được yêu cầu duyệt");
		}

		CourseApprovalStatus status = CourseApprovalStatus.fromCode(approvalStatus);

		// chỉ cho phép 2 trạng thái mà client có thể gửi
		if (status != CourseApprovalStatus.DRAFT && status != CourseApprovalStatus.PENDING) {
			throw new BadRequestException("Trạng thái duyệt không hợp lệ");
		}

		course.setCourseApprovalStatus(status);
		return courseMapper.toResponse(courseRepository.save(course));

	}

	@Override
	public CourseResponse approvalAdmin(Integer courseId, ApproveCourseRequest request) {
		Course course = courseRepository.findById(courseId)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));

		CourseApprovalStatus status = CourseApprovalStatus.fromCode(request.getApprovalStatus());

		// Admin chỉ được phép set APPROVED hoặc REJECTED
		if (status != CourseApprovalStatus.APPROVED && status != CourseApprovalStatus.REJECTED) {
			throw new BadRequestException("Trạng thái duyệt không hợp lệ cho admin");
		}

		course.setCourseApprovalStatus(status);
		course.setApprovedAt(request.getApprovedAt() != null ? request.getApprovedAt() : new Date());

		if (status == CourseApprovalStatus.REJECTED) {
			if (request.getRejectReason() == null || request.getRejectReason().isBlank()) {
				throw new BadRequestException("Phải nhập lý do từ chối");
			}
			course.setRejectReason(request.getRejectReason());
			course.setActive(false);
		} else if (status == CourseApprovalStatus.APPROVED) {
			course.setRejectReason(null);
			course.setActive(true);
		}

		return courseMapper.toResponse(courseRepository.save(course));
	}

	@Override
	public List<ChapterResponse> checkChapter(Integer courseId) {
		Course course = courseRepository.findById(courseId)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));

		return course.getChapters().stream()
				.filter(chapter -> chapter.isActive())
				.filter(c -> c.getLessons().size() < 2) // lọc những chapter chưa đủ bài học
				.map(chapterMapper::toResponse)
				.toList();
	}

	@Override
	public void blockCourse(Integer courseId, BlockCourseRequest request) {
	    Course course = courseRepository.findById(courseId)
	            .orElseThrow(() -> new RuntimeException("Khoá học không tồn tại"));

	    course.setActive(request.isActive());

	    if (!request.isActive()) {
	        // Khoá khóa học
	        course.setRejectReason(request.getRejectReason());

	        courseRepository.save(course);

	        // Gửi mail thông báo cho giảng viên
	        sendMail.sendCourseLockedNotification(
	                course.getAccount().getEmail(),
	                course.getAccount().getFullname(),
	                course.getTitle(),
	                course.getRejectReason(),
	                course.getUpdatedAt()
	        );

	    } else {
	        // Mở khoá khóa học
	        course.setRejectReason("Khoá học của bạn đã được mở khoá");

	        courseRepository.save(course);

	        // (Tuỳ chọn) gửi mail mở khoá
	        sendMail.sendCourseLockedNotification(
	                course.getAccount().getEmail(),
	                course.getAccount().getFullname(),
	                course.getTitle(),
	                course.getRejectReason(),
	                course.getUpdatedAt()
	        );
	    }
	}


	@Transactional
	public CourseResponse cloneCourse(Integer courseId) {

		// 1️ Lấy course gốc
		Course originalCourse = courseRepository.findById(courseId)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));

		// 2️ Tạo course mới
		Course newCourse = new Course();
		newCourse.setTitle(originalCourse.getTitle()+ " (bản sao)");
		newCourse.setSlug(SlugUtil.generateUniqueSlug(originalCourse.getTitle(), courseRepository));

		String oldImage = originalCourse.getImageUrl();
		if (oldImage != null) {
			String ext = getFileExtension(oldImage);
			String newImageKey = "images/public/image-" + UUID.randomUUID() + ext;

			s3Util.copyFile(
				s3Util.extractKeyFromUrl(oldImage),
				newImageKey
			);

			newCourse.setImageUrl(newImageKey);
		}

		
		newCourse.setDescription(originalCourse.getDescription());
		newCourse.setShortDescription(originalCourse.getShortDescription());
		newCourse.setPrice(originalCourse.getPrice());

		newCourse.setApprovalStatus(0); // CHƯA DUYỆT
		newCourse.setActive(false);
		newCourse.setDeleted(false);

		newCourse.setAccount(originalCourse.getAccount());
		newCourse.setCategory(originalCourse.getCategory());

		courseRepository.save(newCourse);

		// 3 Clone Chapter + Lesson
		for (Chapter oldChapter : originalCourse.getChapters()) {

			Chapter newChapter = new Chapter();
			newChapter.setTitle(oldChapter.getTitle());
			newChapter.setChapterOrder(oldChapter.getChapterOrder());
			newChapter.setActive(oldChapter.isActive());
			newChapter.setCourse(newCourse);

			chapterRepository.save(newChapter);

			for (Lesson oldLesson : oldChapter.getLessons()) {

				Lesson newLesson = new Lesson();
				newLesson.setTitle(oldLesson.getTitle());
				newLesson.setDescription(oldLesson.getDescription());
				if (oldLesson.getVideoKey() != null) {
					String ext = getFileExtension(oldLesson.getVideoKey());
					String newVideoKey = "videos/lessons/video-" + UUID.randomUUID() + ext;

					s3Util.copyFile(
						s3Util.extractKeyFromUrl(oldLesson.getVideoKey()),
						newVideoKey
					);

					newLesson.setVideoKey(newVideoKey);
				}


				newLesson.setLessonOrder(oldLesson.getLessonOrder());
				newLesson.setDuration(oldLesson.getDuration());
				newLesson.setActive(oldLesson.isActive());
				newLesson.setChapter(newChapter);

				lessonRepository.save(newLesson);
			}
		}

		// 4️ Clone Quiz → Question → Answer
		for (Quiz oldQuiz : originalCourse.getQuizes()) {

			Quiz newQuiz = new Quiz();
			newQuiz.setTitle(oldQuiz.getTitle());
			newQuiz.setCourse(newCourse);

			quizRepository.save(newQuiz);

			for (Question oldQuestion : oldQuiz.getQuestions()) {

				Question newQuestion = new Question();
				newQuestion.setTitle(oldQuestion.getTitle());
				newQuestion.setStatus(oldQuestion.isStatus());
				newQuestion.setQuiz(newQuiz);

				newQuiz.addQuestion(newQuestion);

				for (Answer oldAnswer : oldQuestion.getAnswers()) {

					Answer newAnswer = new Answer();
					newAnswer.setTitle(oldAnswer.getTitle());
					newAnswer.setCorrect(oldAnswer.isCorrect());

					newQuestion.addAnswer(newAnswer);
				}
			}

			// do Quiz có cascade ALL → chỉ cần save quiz
			quizRepository.save(newQuiz);
		}
		Double discountPercent = 0.0;
		Date startDate = null;
		Date endDate = null;

		if (originalCourse.getDiscountCourses() != null
				&& !originalCourse.getDiscountCourses().isEmpty()) {

			DiscountCourse oldDC = originalCourse.getDiscountCourses().get(0);

			if (oldDC.getDiscount() != null && oldDC.getDiscount().isActive()) {
				discountPercent = oldDC.getDiscount().getDiscountPercent();
				startDate = oldDC.getStartDate(); // hoặc null nếu bạn muốn reset
				endDate = oldDC.getEndDate();
			}
		}

		// tạo discount và discountCourse default
		DiscountDefaultRequest discountDefaultRequest = new DiscountDefaultRequest();
		discountDefaultRequest.setAccountId(newCourse.getAccount().getId());
		discountDefaultRequest.setCourseId(newCourse.getId());
		discountDefaultRequest.setActive(true);
		discountDefaultRequest.setDefaultDiscount(true);
		discountDefaultRequest.setDiscountPercent(discountPercent);
		discountDefaultRequest.setStartDate(startDate);
		discountDefaultRequest.setEndDate(endDate);

		discountService.createDefaultDiscount(discountDefaultRequest);

		// 5️ Khóa course cũ
		// originalCourse.setActive(false);
		// courseRepository.save(originalCourse);

		return courseMapper.toResponse(newCourse);
	}


	public String getFileExtension(String keyOrUrl) {
		String key = s3Util.extractKeyFromUrl(keyOrUrl);

		int lastDot = key.lastIndexOf(".");
		if (lastDot == -1) return "";

		return key.substring(lastDot); // ".png", ".jpg", ".mp4"
	}

}
