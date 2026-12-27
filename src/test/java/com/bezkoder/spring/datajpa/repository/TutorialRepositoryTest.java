package com.bezkoder.spring.datajpa.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.bezkoder.spring.datajpa.model.Tutorial;

@DataJpaTest
class TutorialRepositoryTest {

	@Autowired
	private TutorialRepository tutorialRepository;

	@Test
	void findByPublishedReturnsOnlyMatchingTutorials() {
		tutorialRepository.save(new Tutorial("Draft", "Not ready", false));
		tutorialRepository.save(new Tutorial("Published One", "Ready", true));

		List<Tutorial> published = tutorialRepository.findByPublished(true);

		assertThat(published)
				.extracting(Tutorial::getTitle)
				.containsExactly("Published One");
	}

	@Test
	void findByTitleContainingIgnoreCaseMatchesSubstrings() {
		tutorialRepository.save(new Tutorial("Spring Boot Basics", "Core concepts", true));
		tutorialRepository.save(new Tutorial("JPA Deep Dive", "Entities and queries", false));

		List<Tutorial> matches = tutorialRepository.findByTitleContainingIgnoreCase("spring");

		assertThat(matches)
				.extracting(Tutorial::getTitle)
				.containsExactly("Spring Boot Basics");
	}
}
