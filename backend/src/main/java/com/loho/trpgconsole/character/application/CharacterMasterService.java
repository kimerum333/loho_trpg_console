package com.loho.trpgconsole.character.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.character.domain.CharacterClass;
import com.loho.trpgconsole.character.domain.CharacterClassRepository;
import com.loho.trpgconsole.character.domain.Creed;
import com.loho.trpgconsole.character.domain.CreedRepository;
import com.loho.trpgconsole.character.domain.CreedTag;
import com.loho.trpgconsole.character.domain.CreedTagRepository;
import com.loho.trpgconsole.character.domain.Race;
import com.loho.trpgconsole.character.domain.RaceRepository;
import com.loho.trpgconsole.character.domain.Subclass;
import com.loho.trpgconsole.character.domain.SubclassRepository;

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
