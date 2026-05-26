package com.idcn.usesrfeedback.feedbackDTO;

import lombok.Data;

import java.util.UUID;

@Data
public class FeedbackRequestDTO {
    private UUID extneralusersgeneralid;
    private String typeOfFeedback;
    private String typeOfArea;
    private String feedbackName;
    private String feedbackBody;
    private Integer countryId;
    private Integer languageId;
    private String urlLink;
}
