package com.project.agepredictor.repo;

import com.project.agepredictor.model.Image;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ImageRepository extends JpaRepository<Image, Long> {
    Optional<Image> findByFileName(String filename);

    Page<Image> findAllPage(Pageable pageable);

    List<Image> findByContentType(String contentType);

    boolean existsByFileName(String filename);

}
