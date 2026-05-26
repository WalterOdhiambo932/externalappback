package com.idcn.usesrfeedback.feedbackEntity;

import lombok.Data;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;
@Data
@Table("feedback_by_user")
public class FeedbackEntity {

    @PrimaryKeyColumn(name = "extneralusersgeneralid", ordinal = 0, type = PrimaryKeyType.PARTITIONED)
    private UUID extneralusersgeneralid;

    @PrimaryKeyColumn(name = "feedback_id", ordinal = 1, type = PrimaryKeyType.CLUSTERED)
    @CassandraType(type = CassandraType.Name.TIMEUUID)
    private UUID feedbackId;

    @Column("type_of_feedback")
    private String typeOfFeedback;

    @Column("type_of_area")
    private String typeOfArea;

    @Column("feedback_name")
    private String feedbackName;

    @Column("feedback_body")
    private String feedbackBody;

    @Column("created_at")
    private Instant createdAt;

    private String status;

    @Column("url_link")
    private String urlLink;
    @Column("created_by")
    private UUID createdBy;



    @Column("updated_by")
    private UUID updatedBy;

    @Column("updated_on")
    private Instant updatedOn;

    @Column("language_id")
    private Integer languageId;

    @Column("country_id")
    private Integer countryId; // The missing field

    // Getters and Setters
}