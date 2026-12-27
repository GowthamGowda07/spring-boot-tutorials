package com.bezkoder.spring.datajpa.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.bezkoder.spring.datajpa.dto.TutorialRequest;
import com.bezkoder.spring.datajpa.dto.TutorialResponse;
import com.bezkoder.spring.datajpa.exception.ResourceNotFoundException;
import com.bezkoder.spring.datajpa.service.TutorialService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(TutorialController.class)
class TutorialControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private TutorialService tutorialService;

	@Test
	void getAllTutorialsReturnsOkWhenNonEmpty() throws Exception {
		List<TutorialResponse> tutorials = List.of(
				new TutorialResponse(1L, "Spring Boot", "Intro guide", false),
				new TutorialResponse(2L, "JPA", "Data access", true));
		when(tutorialService.findAll(null)).thenReturn(tutorials);

		mockMvc.perform(get("/api/tutorials"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].title").value("Spring Boot"))
				.andExpect(jsonPath("$[1].published").value(true));
	}

	@Test
	void getAllTutorialsReturnsNoContentWhenEmpty() throws Exception {
		when(tutorialService.findAll("missing")).thenReturn(List.of());

		mockMvc.perform(get("/api/tutorials").param("title", "missing"))
				.andExpect(status().isNoContent());
	}

	@Test
	void getTutorialByIdReturnsOkWhenFound() throws Exception {
		when(tutorialService.findById(1L))
				.thenReturn(new TutorialResponse(1L, "Spring Boot", "Intro guide", false));

		mockMvc.perform(get("/api/tutorials/{id}", 1L))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1L))
				.andExpect(jsonPath("$.title").value("Spring Boot"));
	}

	@Test
	void getTutorialByIdReturnsNotFoundWhenMissing() throws Exception {
		when(tutorialService.findById(99L))
				.thenThrow(new ResourceNotFoundException("Tutorial not found with id: 99"));

		mockMvc.perform(get("/api/tutorials/{id}", 99L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Tutorial not found with id: 99"));
	}

	@Test
	void getTutorialByIdReturnsBadRequestForInvalidId() throws Exception {
		mockMvc.perform(get("/api/tutorials/{id}", "abc"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void createTutorialReturnsCreatedWithLocationHeader() throws Exception {
		TutorialRequest request = new TutorialRequest("Spring Boot", "Intro guide", false);
		when(tutorialService.create(any(TutorialRequest.class)))
				.thenReturn(new TutorialResponse(10L, "Spring Boot", "Intro guide", false));

		mockMvc.perform(post("/api/tutorials")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "http://localhost/api/tutorials/10"))
				.andExpect(jsonPath("$.id").value(10L))
				.andExpect(jsonPath("$.published").value(false));
	}

	@Test
	void createTutorialReturnsBadRequestWhenTitleIsBlank() throws Exception {
		TutorialRequest request = new TutorialRequest("   ", "Intro guide", false);

		mockMvc.perform(post("/api/tutorials")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.fieldErrors.title").value("Title must not be blank"));
	}

	@Test
	void createTutorialReturnsBadRequestForMalformedJson() throws Exception {
		mockMvc.perform(post("/api/tutorials")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{not valid json"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Malformed request body"));
	}

	@Test
	void updateTutorialReturnsOkWhenFound() throws Exception {
		TutorialRequest request = new TutorialRequest("Updated", "Updated desc", true);
		when(tutorialService.update(eq(1L), any(TutorialRequest.class)))
				.thenReturn(new TutorialResponse(1L, "Updated", "Updated desc", true));

		mockMvc.perform(put("/api/tutorials/{id}", 1L)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Updated"))
				.andExpect(jsonPath("$.published").value(true));
	}

	@Test
	void deleteTutorialReturnsNoContentWhenFound() throws Exception {
		doNothing().when(tutorialService).deleteById(1L);

		mockMvc.perform(delete("/api/tutorials/{id}", 1L))
				.andExpect(status().isNoContent());
	}

	@Test
	void deleteTutorialReturnsNotFoundWhenMissing() throws Exception {
		doThrow(new ResourceNotFoundException("Tutorial not found with id: 42"))
				.when(tutorialService).deleteById(42L);

		mockMvc.perform(delete("/api/tutorials/{id}", 42L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Tutorial not found with id: 42"));
	}

	@Test
	void findByPublishedReturnsNoContentWhenEmpty() throws Exception {
		when(tutorialService.findPublished()).thenReturn(List.of());

		mockMvc.perform(get("/api/tutorials/published"))
				.andExpect(status().isNoContent());
	}
}
