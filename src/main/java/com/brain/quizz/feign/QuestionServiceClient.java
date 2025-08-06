package com.brain.quizz.feign;

import com.brain.quizz.model.Question;
import com.brain.quizz.model.QuestionWrapper;
import com.brain.quizz.model.Response;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "question-service", url = "https://api-gateway-nghe.onrender.com/question-service/question")
public interface QuestionServiceClient {
	@GetMapping("/allQuestions")
	ResponseEntity<List<Question>> getAllQuestions();

	@GetMapping("/category/{categoryName}")
	ResponseEntity<List<Question>> getQuestionsByCategory(@PathVariable String categoryName);

	@PostMapping("/add")
	ResponseEntity<String> addQuestion(@RequestBody Question question);

	@GetMapping("/generate")
	ResponseEntity<List<Integer>> getQuestionsForQuiz(
			@RequestParam String categoryName,
			@RequestParam Integer numQuestions);

	@PostMapping("/getQuestions")
	ResponseEntity<List<QuestionWrapper>> getQuestionsByIds(@RequestBody List<Integer> questionIds);

	@PostMapping("/getScore")
	ResponseEntity<Integer> getScore(@RequestBody List<Response> responses);
}