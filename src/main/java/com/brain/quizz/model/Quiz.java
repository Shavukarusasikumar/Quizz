package com.brain.quizz.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter

public class Quiz {

	private Long id;
	private String title;
	private List<Integer> questions;
}
