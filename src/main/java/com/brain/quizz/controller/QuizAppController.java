package com.brain.quizz.controller;

import com.brain.quizz.feign.QuestionServiceClient;
import com.brain.quizz.feign.QuizServiceClient;
import com.brain.quizz.model.Question;
import com.brain.quizz.model.QuestionWrapper;
import com.brain.quizz.model.Quiz;
import com.brain.quizz.model.QuizDto;
import com.brain.quizz.model.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class QuizAppController {
	private final QuizServiceClient quizService;
	private final QuestionServiceClient questionService;

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("categories", List.of("Java", "Python", "SQL", "Spring", "Docker"));
		return "index";
	}

	@GetMapping("/create")
	public String showCreateQuizForm(Model model) {
		model.addAttribute("quizDto", new QuizDto());
		model.addAttribute("categories", List.of("Java", "Python", "SQL", "Spring", "Docker"));
		return "create-quiz";
	}

	@PostMapping("/create")
	public String createQuiz(@ModelAttribute QuizDto quizDto, Model model) {
		try {
			log.info("Creating quiz with category: {}, numQ: {}, title: {}", quizDto.getCategory(),
					quizDto.getNumQ(), quizDto.getTitle());

			ResponseEntity<String> response = quizService.createQuiz(quizDto);

			if (response.getStatusCode().is2xxSuccessful()) {
				model.addAttribute("message", "Quiz created successfully! " + response.getBody());
			} else {
				model.addAttribute("error", "Failed to create quiz: " + response.getBody());
			}
		} catch (Exception e) {
			log.error("Error creating quiz", e);
			model.addAttribute("error", "Error creating quiz: " + e.getMessage());
		}

		model.addAttribute("categories", List.of("Java", "Python", "SQL", "Spring", "Docker"));
		return "create-quiz";
	}

	@GetMapping("/quiz/{id}")
	public String takeQuiz(@PathVariable Long id, Model model) {
		try {
			log.info("Getting quiz with id: {}", id);
			ResponseEntity<List<QuestionWrapper>> response = quizService.getQuiz(id);

			if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
				model.addAttribute("questions", response.getBody());
				model.addAttribute("quizId", id);
				return "take-quiz";
			} else {
				model.addAttribute("error", "Failed to load quiz");
				return "redirect:/";
			}
		} catch (Exception e) {
			log.error("Error getting quiz", e);
			model.addAttribute("error", "Error loading quiz: " + e.getMessage());
			return "redirect:/";
		}
	}

	@PostMapping("/submit/{id}")
	public String submitQuiz(@PathVariable Long id, @RequestParam Map<String, String> allParams,
			Model model) {
		try {
			List<Response> responses = allParams.entrySet().stream()
					.filter(e -> e.getKey().startsWith("response_"))
					.map(e -> new Response(Long.parseLong(e.getKey().split("_")[1]), e.getValue()))
					.collect(Collectors.toList());

			log.info("Submitting quiz with id: {} and {} responses", id, responses.size());
			ResponseEntity<Integer> scoreResponse = quizService.submitQuiz(id, responses);

			if (scoreResponse.getStatusCode().is2xxSuccessful()
					&& scoreResponse.getBody() != null) {
				model.addAttribute("score", scoreResponse.getBody());
				model.addAttribute("total", responses.size());
				return "quiz-result";
			} else {
				model.addAttribute("error", "Failed to submit quiz");
				return "redirect:/";
			}
		} catch (Exception e) {
			log.error("Error submitting quiz", e);
			model.addAttribute("error", "Error submitting quiz: " + e.getMessage());
			return "redirect:/";
		}
	}

	@GetMapping("/manage")
	public String manageQuestions(Model model) {
		try {
			log.info("Getting all questions");
			ResponseEntity<List<Question>> response = questionService.getAllQuestions();

			if (response.getStatusCode().is2xxSuccessful()) {
				model.addAttribute("questions", response.getBody());
			} else {
				model.addAttribute("questions", List.of());
				model.addAttribute("error", "Failed to load questions");
			}
		} catch (Exception e) {
			log.error("Error getting questions", e);
			model.addAttribute("questions", List.of());
			model.addAttribute("error", "Error loading questions: " + e.getMessage());
		}

		return "manage-questions";
	}

	@PostMapping("/add-question")
	public String addQuestion(@ModelAttribute Question question) {
		try {
			log.info("Adding question: {}", question.getQuestionTitle());
			questionService.addQuestion(question);
		} catch (Exception e) {
			log.error("Error adding question", e);
		}
		return "redirect:/manage";
	}

	@GetMapping("/quizzes")
	public String showAllQuizzes(Model model) {
		try {
			log.info("Getting all quizzes for participation");
			ResponseEntity<List<Quiz>> response = quizService.getAllQuizzes();

			if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
				model.addAttribute("quizzes", response.getBody());
				log.info("Found {} quizzes", response.getBody().size());
			} else {
				model.addAttribute("quizzes", List.of());
				model.addAttribute("error", "Failed to load quizzes");
				log.warn("Failed to load quizzes: {}", response.getStatusCode());
			}
		} catch (Exception e) {
			log.error("Error getting quizzes", e);
			model.addAttribute("quizzes", List.of());
			model.addAttribute("error", "Error loading quizzes: " + e.getMessage());
		}

		return "quizzes";
	}
}
