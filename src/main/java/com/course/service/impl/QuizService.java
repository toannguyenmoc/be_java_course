package com.course.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.annotations.Check;
import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.QuizInstructorMapper;
import com.course.mapper.QuizMapper;
import com.course.model.Answer;
import com.course.model.Course;
import com.course.model.Question;
import com.course.model.Quiz;
import com.course.model.QuizAccount;
import com.course.model.QuizDetailAccount;
import com.course.payload.PaginationResponse;
import com.course.repository.AnswerRepository;
import com.course.repository.CourseRepository;
import com.course.repository.QuizAccountRepository;
import com.course.repository.QuizRepository;
import com.course.request.AnswerRequest;
import com.course.request.CheckAnswerRequest;
import com.course.request.QuestionRequest;
import com.course.request.QuizDetailAccountRequest;
import com.course.request.QuizRequest;
import com.course.response.QuizAccountResponse;
import com.course.response.QuizDetailAccountResponse;
import com.course.response.QuizInstructorResponse;
import com.course.response.QuizResponse;
import com.course.service.filter.FQuizService;
import com.course.service.iface.IQuestionService;
import com.course.service.iface.IQuizDetailAccountService;
import com.course.service.iface.IQuizService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class QuizService implements IQuizService {

	@Autowired
	private QuizRepository quizRepository;
	@Autowired
	private QuizMapper quizMapper;
	@Autowired
	private CourseRepository courseRepository;

	@Autowired
	private IQuestionService iQuestionService;

	@Autowired
	@Lazy
	private AnswerRepository answerRepository;

	@Autowired
	@Lazy
	private IQuizDetailAccountService iQuizDetailAccountService;

	@Autowired
	@Lazy
	private QuizAccountService quizAccountService;

	@Autowired
	private QuizAccountRepository quizAccountRepository;

	@Autowired
	private QuizInstructorMapper quizInstructorMapper;

	@Override
	public QuizResponse findById(Integer id) {
		Quiz quizModel = quizRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quiz với id: " + id));
		return quizMapper.toResponse(quizModel, iQuestionService);
	}

	@Override
	@Transactional
	public QuizResponse create(QuizRequest quizRequest) {
		Quiz quiz = new Quiz();
		quiz.setTitle(quizRequest.getTitle());

		if (quizRequest.getCourseId() != null) {
			Course course = courseRepository.findById(quizRequest.getCourseId())
					.orElseThrow(() -> new ResourceNotFoundException("Course not found"));
			quiz.setCourse(course);
		}

		for (QuestionRequest qDto : quizRequest.getQuestions()) {

			if (qDto.getAnswers() == null || qDto.getAnswers().size() < 2 || qDto.getAnswers().size() > 4) {
				throw new IllegalArgumentException("Mỗi câu hỏi phải có từ 2 đến 4 câu trả lời.");
			}
			long correctCount = qDto.getAnswers().stream().filter(AnswerRequest::getCorrect).count();
			if (correctCount == 0) {
				throw new IllegalArgumentException("Mỗi câu hỏi phải có ít nhất một đáp án đúng.");
			}

			// Tạo Question
			Question question = new Question();
			question.setTitle(qDto.getTitle());
			question.setStatus(qDto.isStatus());

			for (AnswerRequest aDto : qDto.getAnswers()) {
				Answer answer = new Answer();
				answer.setTitle(aDto.getTitle());
				answer.setCorrect(aDto.getCorrect() != null ? aDto.getCorrect() : false);

				question.addAnswer(answer);
			}

			quiz.addQuestion(question);
		}

		Quiz savedQuiz = quizRepository.save(quiz);

		return quizMapper.toResponse(savedQuiz, iQuestionService);
	}

	/////////////////

	@Override
	@Transactional
	public QuizResponse update(Integer id, QuizRequest req) {

		Quiz quiz = quizRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quiz với id: " + id));
		quiz.setTitle(req.getTitle());

		updateQuestions(quiz, req.getQuestions());

		Quiz saved = quizRepository.save(quiz);
		return quizMapper.toResponse(saved, iQuestionService);
	}

	// CẬP NHẬT DANH SÁCH QUESTION VÀ ANSWER
	private void updateQuestions(Quiz quiz, List<QuestionRequest> questionReqs) {

		List<Question> current = quiz.getQuestions();

		// map current list
		Map<Integer, Question> map = current.stream()
				.collect(Collectors.toMap(Question::getId, q -> q));

		// ID phía client
		Set<Integer> requestIds = questionReqs.stream()
				.map(QuestionRequest::getId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

		// 1. XÓA QUESTION không còn xuất hiện
		current.removeIf(q -> !requestIds.contains(q.getId()));

		// 2. ADD/UPDATE
		for (QuestionRequest rq : questionReqs) {

			if (rq.getId() != null && map.containsKey(rq.getId())) {
				// UPDATE
				Question q = map.get(rq.getId());
				updateExistingQuestion(q, rq);
			} else {
				// CREATE
				Question newQ = createNewQuestion(quiz, rq);
				current.add(newQ);
			}
		}
	}

	private Question updateExistingQuestion(Question question, QuestionRequest req) {
		question.setTitle(req.getTitle());

		updateAnswers(question, req.getAnswers());

		return question;
	}

	private Question createNewQuestion(Quiz quiz, QuestionRequest req) {

		Question q = new Question();
		q.setTitle(req.getTitle());
		q.setQuiz(quiz);

		List<Answer> answers = req.getAnswers().stream()
				.map(aReq -> createNewAnswer(q, aReq))
				.collect(Collectors.toList());

		q.setAnswers(answers);

		return q;
	}

	private void updateAnswers(Question question, List<AnswerRequest> answerReqs) {

		List<Answer> current = question.getAnswers();

		Map<Integer, Answer> map = current.stream()
				.collect(Collectors.toMap(Answer::getId, a -> a));

		Set<Integer> requestIds = answerReqs.stream()
				.map(AnswerRequest::getId)
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

		current.removeIf(a -> !requestIds.contains(a.getId()));

		for (AnswerRequest rq : answerReqs) {

			if (rq.getId() != null && map.containsKey(rq.getId())) {
				updateExistingAnswer(map.get(rq.getId()), rq);
			} else {
				Answer newA = createNewAnswer(question, rq);
				current.add(newA);
			}
		}
	}

	private Answer updateExistingAnswer(Answer answer, AnswerRequest req) {
		answer.setTitle(req.getTitle());
		answer.setCorrect(req.getCorrect());
		return answer;
	}

	private Answer createNewAnswer(Question question, AnswerRequest req) {

		Answer ans = new Answer();
		ans.setTitle(req.getTitle());
		ans.setCorrect(req.getCorrect());
		ans.setQuestion(question);

		return ans;
	}

	////////////////////////////////////////////////////////////////////////////

	@Override
	public QuizResponse delete(Integer id) {
		QuizResponse quizResponse = findById(id);
		quizRepository.deleteById(id);
		return quizResponse;
	}

	@Override
	public PaginationResponse<QuizResponse> findAll(Pageable pageable, String title, Integer courseId,
			Integer accountId) {

		Specification<Quiz> spec = FQuizService.filterSpec(title, courseId, accountId);

		Page<Quiz> pageResult = quizRepository.findAll(spec, pageable);

		List<QuizResponse> dtos = quizMapper.toResponseList(pageResult.getContent(), iQuestionService);

		return PaginationResponse.<QuizResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

	// danh cho client
	@Override
	public List<QuizResponse> findByCourseId(Integer courseId) {

		List<Quiz> quizModel = quizRepository.findByCourseId(courseId);
		if (quizModel.isEmpty()) {
			throw new ResourceNotFoundException("Không tìm thấy quiz nào cho courseId: " + courseId);
		}
		return quizMapper.toResponseList(quizModel, iQuestionService);
	}

	// check answer for client submit quiz
	@Override
	@Transactional
	public List<QuizDetailAccountResponse> checkAnswer(List<CheckAnswerRequest> request) {

		// Lấy tất cả answerId mà FE gửi xuống
		List<Integer> answerIdsClient = extractAnswerIds(request);

		// Lấy tất cả Answer từ DB
		List<Answer> answers = answerRepository.findByIdIn(answerIdsClient);

		// Map để lookup nhanh
		Map<Integer, Answer> answerMap = mapAnswersById(answers);

		QuizAccountResponse quizAccountRes = quizAccountService.findById(request.get(0).getQuizAccountId());

		// Lấy chi tiết kết quả từng câu hỏi
		List<QuizDetailAccountRequest> questionResults = getQuestionResults(request, answerMap,
				quizAccountRes.getQuizDetailAccounts());

		// them quiz detail account vao db
		List<QuizDetailAccountResponse> results = iQuizDetailAccountService.createAll(questionResults);

		return results;
	}

	// ------------------- private helper methods -------------------

	private List<Integer> extractAnswerIds(List<CheckAnswerRequest> request) {
		return request.stream()
				.flatMap(r -> r.getAnswers().stream())
				.map(a -> (Integer) a.get("id"))
				.toList();
	}

	private Map<Integer, Answer> mapAnswersById(List<Answer> answers) {
		return answers.stream().collect(Collectors.toMap(Answer::getId, a -> a));
	}

	private List<QuizDetailAccountRequest> getQuestionResults(
			List<CheckAnswerRequest> request,
			Map<Integer, Answer> answerMap,
			List<QuizDetailAccountResponse> quizDetailAccountResponses) {

		List<QuizDetailAccountRequest> results = new ArrayList<>();

		for (CheckAnswerRequest q : request) {

			List<Map<String, Object>> selectedAnswers = q.getAnswers();

			// DANH SÁCH TEXT ĐÁP ÁN
			List<String> answerTexts = new ArrayList<>();
			boolean isCorrect = true; // mặc định đúng, chỉ cần 1 sai → cả câu sai

			// Nếu không chọn đáp án
			if (selectedAnswers.isEmpty()) {
				String merged = "";

				QuizDetailAccountRequest r = new QuizDetailAccountRequest();
				r.setId(findExistingId(q.getQuestionId(), q.getQuizAccountId(), quizDetailAccountResponses));
				r.setQuestionId(q.getQuestionId());
				r.setQuizAccountId(q.getQuizAccountId());
				r.setAnswers(merged);
				r.setResult(false);

				results.add(r);
				continue;
			}

			// Nếu có chọn nhiều đáp án
			for (Map<String, Object> ans : selectedAnswers) {
				String title = ans.get("title").toString();
				answerTexts.add(title);

				Integer answerId = (Integer) ans.get("id");
				Answer answer = answerMap.get(answerId);

				if (answer != null && !answer.isCorrect()) {
					isCorrect = false;
				}
			}

			// GHÉP ĐÁP ÁN: "A,B,C"
			String mergedAnswers = "";
			try {
				mergedAnswers = new ObjectMapper().writeValueAsString(answerTexts);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}

			QuizDetailAccountRequest r = new QuizDetailAccountRequest();
			r.setId(findExistingId(q.getQuestionId(), q.getQuizAccountId(), quizDetailAccountResponses));
			r.setQuestionId(q.getQuestionId());
			r.setQuizAccountId(q.getQuizAccountId());
			r.setAnswers(mergedAnswers);
			r.setResult(isCorrect);

			results.add(r);
		}

		return results;
	}

	private Integer findExistingId(
			Integer questionId,
			Integer quizAccountId,
			List<QuizDetailAccountResponse> oldList) {

		if (oldList == null)
			return null;

		return oldList.stream()
				.filter(x -> x.getQuestionId().equals(questionId) &&
						x.getQuizAccountId().equals(quizAccountId))
				.map(QuizDetailAccountResponse::getId)
				.findFirst()
				.orElse(null);
	}

	@Override
	public List<QuizInstructorResponse> findByCourseIdForTeacher(Integer courseId) {
		List<Quiz> quizModel = quizRepository.findByCourseId(courseId);
		if (quizModel.isEmpty()) {
			throw new ResourceNotFoundException("Không tìm thấy quiz nào cho courseId: " + courseId);
		}
		return quizInstructorMapper.toResponseList(quizModel);
	}

}
