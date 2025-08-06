package com.brain.quizz.feign;

import com.brain.quizz.model.QuestionWrapper;
import com.brain.quizz.model.Quiz;
import com.brain.quizz.model.QuizDto;

import com.brain.quizz.model.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "quiz-service", url = "https://api-gateway-nghe.onrender.com/quiz-service/quiz")
public interface QuizServiceClient {
	@PostMapping("/create")
	ResponseEntity<String> createQuiz(@RequestBody QuizDto quizDto);

	@GetMapping("/getQuiz/{quizId}")
	ResponseEntity<List<QuestionWrapper>> getQuiz(@PathVariable Long quizId);

	@PostMapping("/submit/{quizId}")
	ResponseEntity<Integer> submitQuiz(@PathVariable Long quizId, @RequestBody List<Response> responses);

	@GetMapping("getAll")
	ResponseEntity<List<Quiz>> getAllQuizzes();
}
