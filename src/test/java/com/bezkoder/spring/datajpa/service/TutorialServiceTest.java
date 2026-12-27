package com.bezkoder.spring.datajpa.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.bezkoder.spring.datajpa.dto.TutorialRequest;
import com.bezkoder.spring.datajpa.dto.TutorialResponse;
import com.bezkoder.spring.datajpa.exception.ResourceNotFoundException;
import com.bezkoder.spring.datajpa.model.Tutorial;
import com.bezkoder.spring.datajpa.repository.TutorialRepository;

@ExtendWith(MockitoExtension.class)
class TutorialServiceTest {

	@Mock
	private TutorialRepository tutorialRepository;

	@InjectMocks
	private TutorialService tutorialService;

	@Test
	void findAllTreatsBlankTitleAsUnfiltered() {
		when(tutorialRepository.findAll()).thenReturn(List.of(new Tutorial("A", "desc", false)));

		List<TutorialResponse> result = tutorialService.findAll("   ");

		assertThat(result).hasSize(1);
		verify(tutorialRepository).findAll();
	}

	@Test
	void findAllTrimsTitleBeforeSearching() {
		when(tutorialRepository.findByTitleContainingIgnoreCase("spring"))
				.thenReturn(List.of(new Tutorial("Spring Boot", "desc", true)));

		List<TutorialResponse> result = tutorialService.findAll("  spring ");

		assertThat(result).extracting(TutorialResponse::title).containsExactly("Spring Boot");
	}

	@Test
	void createTrimsTitleAndDefaultsPublishedToFalse() {
		when(tutorialRepository.save(any(Tutorial.class))).thenAnswer(invocation -> invocation.getArgument(0));

		TutorialResponse created = tutorialService.create(new TutorialRequest("  Spring  ", "Guide", true));

		ArgumentCaptor<Tutorial> captor = ArgumentCaptor.forClass(Tutorial.class);
		verify(tutorialRepository).save(captor.capture());
		assertThat(captor.getValue().getTitle()).isEqualTo("Spring");
		assertThat(captor.getValue().isPublished()).isFalse();
		assertThat(created.published()).isFalse();
	}

	@Test
	void updatePreservesPublishedWhenOmitted() {
		Tutorial existing = new Tutorial("Old", "Old desc", true);
		when(tutorialRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(tutorialRepository.save(existing)).thenReturn(existing);

		TutorialResponse updated = tutorialService.update(1L, new TutorialRequest("  New  ", "New desc", null));

		assertThat(updated.title()).isEqualTo("New");
		assertThat(updated.description()).isEqualTo("New desc");
		assertThat(updated.published()).isTrue();
	}

	@Test
	void deleteByIdThrowsWhenMissing() {
		when(tutorialRepository.existsById(99L)).thenReturn(false);

		assertThatThrownBy(() -> tutorialService.deleteById(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("99");
	}
}
