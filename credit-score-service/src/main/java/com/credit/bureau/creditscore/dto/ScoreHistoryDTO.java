package com.credit.bureau.creditscore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoreHistoryDTO {
    private Long id;
    private Integer scoreAtTime;
    private String categoryAtTime;
    private String changeReason;
    private LocalDateTime recordDate;
}

