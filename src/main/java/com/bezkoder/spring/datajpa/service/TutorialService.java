package com.bezkoder.spring.datajpa.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bezkoder.spring.datajpa.dto.TutorialRequest;
import com.bezkoder.spring.datajpa.dto.TutorialResponse;
import com.bezkoder.spring.datajpa.exception.ResourceNotFoundException;
import com.bezkoder.spring.datajpa.model.Tutorial;
import com.bezkoder.spring.datajpa.repository.TutorialRepository;

@Service
@Transactional(readOnly = true)
public class TutorialService {

	private final TutorialRepository tutorialRepository;

	public TutorialService(TutorialRepository tutorialRepository) {
		this.tutorialRepository = tutorialRepository;
	}

	public List<TutorialResponse> findAll(String title) {
		List<Tutorial> tutorials = (title == null || title.isBlank())
				? tutorialRepository.findAll()
				: tutorialRepository.findByTitleContainingIgnoreCase(title.trim());

		return tutorials.stream()
				.map(TutorialResponse::from)
				.toList();
	}

	public TutorialResponse findById(long id) {
		Tutorial tutorial = tutorialRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Tutorial not found with id: " + id));
		return TutorialResponse.from(tutorial);
	}

	public List<TutorialResponse> findPublished() {
		return tutorialRepository.findByPublished(true).stream()
				.map(TutorialResponse::from)
				.toList();
	}

	@Transactional
	public TutorialResponse create(TutorialRequest request) {
		Tutorial tutorial = new Tutorial(request.title().trim(), request.description(), false);
		return TutorialResponse.from(tutorialRepository.save(tutorial));
	}

	@Transactional
	public TutorialResponse update(long id, TutorialRequest request) {
		Tutorial tutorial = tutorialRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Tutorial not found with id: " + id));

		tutorial.setTitle(request.title().trim());
		tutorial.setDescription(request.description());
		if (request.published() != null) {
			tutorial.setPublished(request.published());
		}

		return TutorialResponse.from(tutorialRepository.save(tutorial));
	}

	@Transactional
	public void deleteById(long id) {
		if (!tutorialRepository.existsById(id)) {
			throw new ResourceNotFoundException("Tutorial not found with id: " + id);
		}
		tutorialRepository.deleteById(id);
	}

	@Transactional
	public void deleteAll() {
		tutorialRepository.deleteAll();
	}
}
