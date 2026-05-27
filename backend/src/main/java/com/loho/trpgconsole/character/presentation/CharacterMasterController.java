package com.loho.trpgconsole.character.presentation;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.loho.trpgconsole.character.application.CharacterMasterService;
import com.loho.trpgconsole.character.domain.ClassArchetype;

@RestController
@RequestMapping("/api/character-masters")
public class CharacterMasterController {

    private final CharacterMasterService characterMasterService;

    public CharacterMasterController(CharacterMasterService characterMasterService) {
        this.characterMasterService = characterMasterService;
    }

    @GetMapping("/races")
    public List<RaceResponse> getRaces() {
        return characterMasterService.getActiveRaces().stream()
                .map(RaceResponse::from)
                .toList();
    }

    @GetMapping("/classes")
    public List<CharacterClassResponse> getClasses() {
        return characterMasterService.getActiveClasses().stream()
                .map(CharacterClassResponse::from)
                .toList();
    }

    @GetMapping("/subclasses")
    public List<SubclassResponse> getSubclasses() {
        return characterMasterService.getActiveSubclasses().stream()
                .map(SubclassResponse::from)
                .toList();
    }

    @GetMapping("/creed-tags")
    public List<CreedTagResponse> getCreedTags() {
        return characterMasterService.getActiveCreedTags().stream()
                .map(CreedTagResponse::from)
                .toList();
    }

    @GetMapping("/creeds")
    public List<CreedResponse> getCreeds() {
        return characterMasterService.getActiveCreeds().stream()
                .map(CreedResponse::from)
                .toList();
    }

    @GetMapping("/class-groups")
    public List<CharacterClassGroupResponse> getClassGroups() {
        Map<ClassArchetype, List<CharacterClassResponse>> classesByArchetype = characterMasterService.getActiveClasses()
                .stream()
                .map(CharacterClassResponse::from)
                .collect(Collectors.groupingBy(CharacterClassResponse::archetype));

        return ClassArchetype.orderedValues().stream()
                .map(archetype -> CharacterClassGroupResponse.of(
                        archetype,
                        classesByArchetype.getOrDefault(archetype, List.of())
                ))
                .toList();
    }
}
