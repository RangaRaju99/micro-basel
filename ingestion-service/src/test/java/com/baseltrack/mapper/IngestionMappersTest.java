package com.baseltrack.mapper;

import com.baseltrack.dto.request.DataFeedRequest;
import com.baseltrack.dto.request.DataFeedUpdateRequest;
import com.baseltrack.dto.request.SourceSystemRequest;
import com.baseltrack.dto.response.*;
import com.baseltrack.entity.*;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class IngestionMappersTest {
    private final SourceSystemMapper sourceMapper = new SourceSystemMapperImpl();
    private final DataFeedMapper feedMapper = new DataFeedMapperImpl();
    private final IngestionScheduleMapper scheduleMapper = new IngestionScheduleMapperImpl();
    private final ScheduleRunMapper runMapper = new ScheduleRunMapperImpl();
    private final DataSubmissionMapper submissionMapper = new DataSubmissionMapperImpl();
    private final SubmissionErrorMapper errorMapper = new SubmissionErrorMapperImpl();

    @Test
    void sourceRequestMapsWithoutInventingUnavailableSourceType() {
        SourceSystem entity = sourceMapper.toEntity(new SourceSystemRequest("SRC", "Source", "BANK", "Description", "ACTIVE"));

        assertEquals("SRC", entity.getCode());
        assertEquals("Source", entity.getName());
        assertEquals("Description", entity.getDescription());
        assertEquals("ACTIVE", entity.getStatus());
        assertNull(sourceMapper.toResponse(entity).sourceType());
    }

    @Test
    void feedUpdatePreservesIdentityAndParentRelationship() {
        DataFeed feed = new DataFeed();
        feed.setId(8L);
        feed.setSourceSystemId(3L);
        feed.setCode("OLD");

        feedMapper.update(new DataFeedUpdateRequest("Updated", "REGULATORY", "csv", "ACTIVE"), feed);

        assertEquals(8L, feed.getId());
        assertEquals(3L, feed.getSourceSystemId());
        assertEquals("OLD", feed.getCode());
        assertEquals("Updated", feed.getName());
        assertEquals("csv", feed.getFormat());
    }

    @Test
    void responsesMapRenamedFieldsAndDoNotExposeInternalStorageReference() {
        IngestionSchedule schedule = new IngestionSchedule();
        schedule.setDataFeedId(4L);
        IngestionScheduleResponse scheduleResponse = scheduleMapper.toResponse(schedule);
        assertEquals(4L, scheduleResponse.feedId());
        assertNull(scheduleResponse.frequency());

        IngestionScheduleRun run = new IngestionScheduleRun();
        run.setStatus("BLOCKED");
        run.setFailureDetails("connector unavailable");
        assertEquals("connector unavailable", runMapper.toResponse(run).failureCategory());

        DataSubmission submission = new DataSubmission();
        submission.setStorageReference("private-file-reference");
        SubmissionResponse submissionResponse = submissionMapper.toResponse(submission);
        assertNull(submissionResponse.originalFileName());

        SubmissionError error = new SubmissionError();
        error.setErrorCode("INVALID_ROW");
        SubmissionErrorResponse errorResponse = errorMapper.toResponse(error);
        assertEquals("INVALID_ROW", errorResponse.errorCode());
    }
}
