package com.bezkoder.spring.datajpa.dto;

import com.bezkoder.spring.datajpa.model.Tutorial;

public record TutorialResponse(Long id, String title, String description, boolean published) {

	public static TutorialResponse from(Tutorial tutorial) {
		return new TutorialResponse(
				tutorial.getId(),
				tutorial.getTitle(),
				tutorial.getDescription(),
				tutorial.isPublished());
	}
}
