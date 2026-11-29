package com.donelog.domain.part;

import com.donelog.domain.project.Project;
import com.donelog.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Part extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // 파트 여러 개 → 프로젝트 하나
    @JoinColumn(name = "project_id")
    private Project project;

    @Column(nullable = false, length = 50)
    private String name;                                    // 예: 서버, 클라이언트, 아트

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private PartStatus status;

    @Builder
    private Part(Project project, String name) {
        this.project = project;
        this.name = name;
        this.status = PartStatus.IN_PROGRESS;   // 새 파트는 항상 진행 중
    }

    public void rename(String name) {
        this.name = name;
    }

    public void changeStatus(PartStatus status) {
        this.status = status;
    }
}