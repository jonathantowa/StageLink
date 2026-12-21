package com.stagelink.api.backoffice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// banner 테이블의 배너 정보를 관리한다.
@Entity
@Table(name = "banner")
@Getter
@Setter
@NoArgsConstructor
public class Banner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "banner_id")
    private Long bannerId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "image_path", nullable = false, length = 1000)
    private String imagePath;

    @Column(name = "link_path", length = 500)
    private String linkPath;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "ends_at", nullable = false)
    private LocalDateTime endsAt;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
