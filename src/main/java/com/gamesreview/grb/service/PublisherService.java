package com.gamesreview.grb.service;

import com.gamesreview.grb.dto.PublisherRequest;
import com.gamesreview.grb.dto.PublisherResponse;
import com.gamesreview.grb.entity.Publisher;
import com.gamesreview.grb.exception.ResourceNotFoundException;
import com.gamesreview.grb.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublisherService {

    private final PublisherRepository publisherRepository;

    @Transactional(readOnly = true)
    public List<PublisherResponse> getAllPublishers() {
        return publisherRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PublisherResponse getPublisherBySlug(String slug) {
        Publisher publisher = publisherRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with slug: " + slug));
        return mapToResponse(publisher);
    }

    @Transactional(readOnly = true)
    public Publisher getPublisherEntityById(Long id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with id: " + id));
    }

    @Transactional
    public PublisherResponse createPublisher(PublisherRequest request) {
        String baseSlug = generateSlug(request.name());
        String uniqueSlug = baseSlug;
        int counter = 1;
        while (publisherRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = baseSlug + "-" + counter++;
        }

        Publisher publisher = Publisher.builder()
                .name(request.name())
                .slug(uniqueSlug)
                .build();

        Publisher saved = publisherRepository.save(publisher);
        return mapToResponse(saved);
    }

    @Transactional
    public PublisherResponse updatePublisher(Long id, PublisherRequest request) {
        Publisher publisher = getPublisherEntityById(id);

        if (!publisher.getName().equals(request.name())) {
            String baseSlug = generateSlug(request.name());
            String uniqueSlug = baseSlug;
            int counter = 1;
            while (publisherRepository.existsBySlug(uniqueSlug)) {
                Publisher existing = publisherRepository.findBySlug(uniqueSlug).orElse(null);
                if (existing != null && existing.getId().equals(id)) {
                    break;
                }
                uniqueSlug = baseSlug + "-" + counter++;
            }
            publisher.setSlug(uniqueSlug);
        }

        publisher.setName(request.name());
        Publisher updated = publisherRepository.save(publisher);
        return mapToResponse(updated);
    }

    @Transactional
    public void deletePublisher(Long id) {
        Publisher publisher = getPublisherEntityById(id);
        publisherRepository.delete(publisher);
    }

    public String generateSlug(String name) {
        if (name == null) {
            return "";
        }
        String normalized = Normalizer.normalize(name, Normalizer.Form.NFD);
        String slug = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        slug = slug.toLowerCase(Locale.ENGLISH);
        slug = slug.replaceAll("[^a-z0-9\\s-]", "");
        slug = slug.replaceAll("[\\s-]+", "-");
        slug = slug.replaceAll("^-|-$", "");
        return slug.isEmpty() ? "publisher" : slug;
    }

    public PublisherResponse mapToResponse(Publisher publisher) {
        return new PublisherResponse(
                publisher.getId(),
                publisher.getName(),
                publisher.getSlug(),
                publisher.getCreatedAt()
        );
    }
}
