package com.fszuberski.partnerhub.timeline;

import com.fszuberski.partnerhub.applications.ApplicationDirectory;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TimelineController {
    private final TimelineStore timeline;
    private final ApplicationDirectory directory;

    TimelineController(TimelineStore timeline, ApplicationDirectory directory) {
        this.timeline = timeline;
        this.directory = directory;
    }

    @GetMapping("/v2/partners/{partner}/applications/{reference}/timeline")
    List<TimelineEntry> events(@PathVariable String partner, @PathVariable String reference) {
        return timeline.entries(directory.require(partner, reference).id());
    }
}
