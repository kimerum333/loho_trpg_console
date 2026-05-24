package com.lohocms.character.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lohocms.character.domain.CharacterClass;
import com.lohocms.character.domain.CharacterClassRepository;
import com.lohocms.character.domain.Creed;
import com.lohocms.character.domain.CreedRepository;
import com.lohocms.character.domain.CreedTag;
import com.lohocms.character.domain.CreedTagRepository;
import com.lohocms.character.domain.Race;
import com.lohocms.character.domain.RaceRepository;
import com.lohocms.character.domain.Subclass;
import com.lohocms.character.domain.SubclassRepository;

@Service
public class CharacterMasterService {

    private final RaceRepository raceRepository;
    private final CharacterClassRepository characterClassRepository;
    private final SubclassRepository subclassRepository;
    private final CreedTagRepository creedTagRepository;
    private final CreedRepository creedRepository;

    public CharacterMasterService(
            RaceRepository raceRepository,
            CharacterClassRepository characterClassRepository,
            SubclassRepository subclassRepository,
            CreedTagRepository creedTagRepository,
            CreedRepository creedRepository
    ) {
        this.raceRepository = raceRepository;
        this.characterClassRepository = characterClassRepository;
        this.subclassRepository = subclassRepository;
        this.creedTagRepository = creedTagRepository;
        this.creedRepository = creedRepository;
    }

    @Transactional(readOnly = true)
    public List<Race> getActiveRaces() {
        return raceRepository.findAllByActiveTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<CharacterClass> getActiveClasses() {
        return characterClassRepository.findAllByActiveTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<Subclass> getActiveSubclasses() {
        return subclassRepository.findAllByActiveTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<CreedTag> getActiveCreedTags() {
        return creedTagRepository.findAllByActiveTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<Creed> getActiveCreeds() {
        return creedRepository.findAllByActiveTrueOrderByDisplayOrderAsc();
    }
}
