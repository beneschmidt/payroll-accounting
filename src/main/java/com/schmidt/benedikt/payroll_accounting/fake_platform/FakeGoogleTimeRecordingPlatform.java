package com.schmidt.benedikt.payroll_accounting.fake_platform;

import com.schmidt.benedikt.payroll_accounting.common.exception.ApiErrorDto;
import com.schmidt.benedikt.payroll_accounting.fake_platform.application.googletimerecording.FakeGoogleTimeRecordingEntryDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Tag(
        name = "Fake Google Time Recording API",
        description = """
                This controller simulates an external time recording system so the full import process can run
                within a single application startup. In a real-world scenario, this data would originate from
                an external platform rather than being hosted inside the payroll application.
                
                Common application-wide infrastructure such as filters and the global exception handler still
                apply here, although an actual external system would not share these components. The fake
                service intentionally omits bean validation to allow returning malformed or invalid data,
                enabling testing of error handling during the import process.
                """
)
@RestController
@RequestMapping("externalapi/google/timerecordings")
public class FakeGoogleTimeRecordingPlatform {

    private final Logger LOGGER = LoggerFactory.getLogger(FakeGoogleTimeRecordingPlatform.class);

    // temporarily holds timeEntries that can be pushed form the outside to simulate a timerecording system
    // with new entries of different creation times
    private final Set<FakeGoogleTimeRecordingEntryDto> timeEntries = new TreeSet<>(Comparator
            .comparing(FakeGoogleTimeRecordingEntryDto::getCreationTime)
            .thenComparing(FakeGoogleTimeRecordingEntryDto::getEmployee, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(FakeGoogleTimeRecordingEntryDto::getDay, Comparator.nullsLast(Comparator.naturalOrder())));

    @Operation(
            summary = "Get fake Google time recording entries created after a given timestamp",
            description = "Returns all simulated Google time recording entries whose creation time "
                    + "is strictly after the provided 'since' timestamp.",
            parameters = {
                    @Parameter(
                            name = "since",
                            description = "Return entries created after this timestamp (ISO-8601, e.g. 2025-04-03T12:00:00).",
                            example = "2025-04-03T12:00:00",
                            required = true
                    )
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "List of time recording entries created after the specified timestamp",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = FakeGoogleTimeRecordingEntryDto.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid timestamp format",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorDto.class)
                    )
            )
    })
    @GetMapping
    public List<FakeGoogleTimeRecordingEntryDto> getTimeEntryCreatedAfter(@RequestParam LocalDateTime since) {
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - getting all time recording entries created after {}", since);
        return timeEntries.stream().filter(e -> since.isBefore(e.getCreationTime())).toList();
    }

    @Operation(
            summary = "Add temporary fake Google time recording entries",
            description = """
                    Accepts a list of simulated Google time recording entries and stores them in the in-memory
                    fake data store. This endpoint exists solely for testing and is not part of a real external API.
                    When adding a fresh entry here, the real system should automatically pull that information on the
                    next job run.
                    """,
            parameters = {
                    @Parameter(
                            description = "List of time recording entries to insert. Can be partly non valid information",
                            required = true
                    )
            }
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Entries successfully added",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = FakeGoogleTimeRecordingEntryDto.class))
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request body format or invalid entry data",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiErrorDto.class)
                    )
            )
    })
    @PostMapping
    public List<FakeGoogleTimeRecordingEntryDto> addTempTimeEntries(@RequestBody List<FakeGoogleTimeRecordingEntryDto> newTimeEntries) {
        LocalDateTime creationTime = LocalDateTime.now();
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - adding {} new time recording entries with creation time {} ", newTimeEntries.size(), creationTime);
        newTimeEntries.forEach(e -> {
            e.setCreationTime(creationTime);
            timeEntries.add(e);
        });
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - {} new time recording entries with creation time {} added", newTimeEntries.size(), creationTime);
        return newTimeEntries;
    }

    @Operation(
            summary = "Clear all temporary entires of the fake platform to return to a clean state",
            description = "clears the temporary map to be able to throw in new fresh data if something broken was thrown in"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Entries successfully cleared"
            )
    })
    @DeleteMapping()
    public void clear() {
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - clearing the current list");
        int size = timeEntries.size();
        timeEntries.clear();
        LOGGER.info("FAKE GOOGLE TIME RECORDINGS - cleared {} entries", size);
    }

}
