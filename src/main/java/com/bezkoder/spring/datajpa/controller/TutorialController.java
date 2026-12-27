package com.bezkoder.spring.datajpa.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.bezkoder.spring.datajpa.dto.TutorialRequest;
import com.bezkoder.spring.datajpa.dto.TutorialResponse;
import com.bezkoder.spring.datajpa.service.TutorialService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:8081")
@RestController
@RequestMapping("/api")
public class TutorialController {

	private final TutorialService tutorialService;

	public TutorialController(TutorialService tutorialService) {
		this.tutorialService = tutorialService;
	}

	@GetMapping("/tutorials")
	public ResponseEntity<List<TutorialResponse>> getAllTutorials(@RequestParam(required = false) String title) {
		List<TutorialResponse> tutorials = tutorialService.findAll(title);
		return tutorials.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(tutorials);
	}

	@GetMapping("/tutorials/{id}")
	public ResponseEntity<TutorialResponse> getTutorialById(@PathVariable("id") long id) {
		return ResponseEntity.ok(tutorialService.findById(id));
	}

	@PostMapping("/tutorials")
	public ResponseEntity<TutorialResponse> createTutorial(@Valid @RequestBody TutorialRequest request) {
		TutorialResponse created = tutorialService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(created.id())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@PutMapping("/tutorials/{id}")
	public ResponseEntity<TutorialResponse> updateTutorial(
			@PathVariable("id") long id,
			@Valid @RequestBody TutorialRequest request) {
		return ResponseEntity.ok(tutorialService.update(id, request));
	}

	@DeleteMapping("/tutorials/{id}")
	public ResponseEntity<Void> deleteTutorial(@PathVariable("id") long id) {
		tutorialService.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/tutorials")
	public ResponseEntity<Void> deleteAllTutorials() {
		tutorialService.deleteAll();
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/tutorials/published")
	public ResponseEntity<List<TutorialResponse>> findByPublished() {
		List<TutorialResponse> tutorials = tutorialService.findPublished();
		return tutorials.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(tutorials);
	}

}
