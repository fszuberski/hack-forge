package com.fszuberski.partnerhub.notes;

import com.fszuberski.partnerhub.applications.ApplicationDirectory;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class NotesController {
    private final ApplicationDirectory directory;
    private final NoteService notes;

    NotesController(ApplicationDirectory directory, NoteService notes) {
        this.directory = directory;
        this.notes = notes;
    }

    @PostMapping("/ops/{partner}/applications/{reference}/notes")
    @ResponseStatus(HttpStatus.CREATED)
    void add(@PathVariable String partner, @PathVariable String reference, @Valid @RequestBody NewNote note) {
        notes.add(directory.require(partner, reference).id(), note);
    }

    @GetMapping("/v2/partners/{partner}/applications/{reference}/notes")
    List<CaseNote> list(@PathVariable String partner, @PathVariable String reference) {
        return notes.visibleNotes(directory.require(partner, reference).id());
    }
}
